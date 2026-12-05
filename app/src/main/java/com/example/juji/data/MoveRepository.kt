package com.example.juji.data

import android.util.Log
import com.example.juji.data.db.MoveDao
import com.example.juji.data.remote.MoveApi
import com.example.juji.data.remote.MoveEventDto
import com.example.juji.data.remote.toDto
import com.example.juji.data.remote.toMove
import com.example.juji.model.Move
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.io.IOException


object MoveRepository {

    lateinit var dao : MoveDao
    lateinit var api: MoveApi

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private suspend fun applyEvent(event: MoveEventDto){
        when (event.type){
            "created", "updated" -> {
                val dto = event.move ?: return
                val existing = dao.getMoveById(dto.id)
                dao.upsertMoves(listOf(dto.toMove().copy(videoPath = existing?.videoPath)))
            }
            "deleted" -> {
                val id = event.id ?: return
                dao.deleteMove(id)
            }
        }
        Log.d("MoveRepository", "Applied ${event.type} event from server")
    }

    private suspend fun listenForUpdates() {
        while (true) {
            try {
                Log.d("MoveRepository", "Connecting to websocket")
                api.listenForEvents(
                    onConnected = {
                        Log.d("MoveRepository", "Websocket connected")
                        pushPending()
                        syncFromServer()
                    },
                    onEvent = { event -> applyEvent(event) }
                )
                Log.d("MoveRepository", "Websocket closed")
            } catch (e: Exception) {
                Log.e("MoveRepository", "Websocket failed", e)
            }
            _loadError.value = "Server unreachable, showing saved moves"
            delay(5000)
        }
    }

    val moves: StateFlow<List<Move>> by lazy {
        dao.getAllMoves()
            .catch{ e->
                Log.e("MoveRepository", "Could not load moves", e)
                _loadError.value = "Could not load moves"
            }
            .stateIn(scope, SharingStarted.Lazily, emptyList()) }

    fun getMoveById(id: Int): Move? = moves.value.find {it.id == id}

    fun start() {
        scope.launch { listenForUpdates() }
    }

    suspend fun syncFromServer(){
        try {
            val serverMoves = api.getMoves().mapNotNull { dto ->
                val existing = dao.getMoveById(dto.id)
                if (existing?.pending != null) {
                    null
                } else {
                    dto.toMove().copy(videoPath = existing?.videoPath)
                }
            }
            dao.upsertMoves(serverMoves)
            Log.d("MoveRepository", "Refreshed ${serverMoves.size} moves from server")
            _loadError.value = null
        } catch (e: Exception) {
            Log.e("MoveRepository", "Could not refresh moves from server", e)
            _loadError.value = "Server unreachable, showing saved moves"
        }
    }

    suspend fun addMove(newMove: Move): Result<Unit> {
        return try {
            try {
                val created = api.addMove(newMove.toDto())
                dao.upsertMoves(listOf(created.toMove().copy(videoPath = newMove.videoPath)))
                Log.d("MoveRepository", "Added move ${created.id} on server")
            } catch (e: IOException) {
                Log.w("MoveRepository", "Server unreachable, saving move offline", e)
                val tempId = minOf(dao.getMinId() ?: 0, 0) - 1
                dao.insertMove(newMove.copy(id = tempId, pending = "ADD"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("MoveRepository", "Could not add move", e)
            Result.failure(e)
        }
    }

    suspend fun updateMove(id: Int, newMove: Move): Result<Unit> {
        return try {
            val existing = dao.getMoveById(id)
            if (existing?.pending == "ADD") {
                dao.updateMove(newMove.copy(id = id, pending = "ADD"))
                Log.d("MoveRepository", "Updated offline move $id locally")
                return Result.success(Unit)
            }
            try {
                api.updateMove(id, newMove.copy(id = id).toDto())
                dao.updateMove(newMove.copy(id = id, pending = null))
                Log.d("MoveRepository", "Updated move $id on server")
            } catch (e: IOException) {
                Log.w("MoveRepository", "Server unreachable, saving update offline", e)
                dao.updateMove(newMove.copy(id = id, pending = "UPDATE"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("MoveRepository", "Could not update move", e)
            Result.failure(e)
        }
    }

    suspend fun deleteMove(id: Int): Result<Unit> {
        return try {
            val existing = dao.getMoveById(id)
            if (existing?.pending == "ADD") {
                dao.deleteMove(id)
                Log.d("MoveRepository", "Deleted offline move $id locally")
                return Result.success(Unit)
            }
            try {
                api.deleteMove(id)
                dao.deleteMove(id)
                Log.d("MoveRepository", "Deleted move $id on server")
            } catch (e: IOException) {
                Log.w("MoveRepository", "Server unreachable, marking move $id for delete", e)
                if (existing != null) {
                    dao.updateMove(existing.copy(pending = "DELETE"))
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("MoveRepository", "Could not delete move", e)
            Result.failure(e)
        }
    }

    private suspend fun pushPending() {
        val pendingMoves = dao.getPendingMoves()
        if (pendingMoves.isEmpty()) return
        Log.d("MoveRepository", "Pushing ${pendingMoves.size} offline changes")
        for (move in pendingMoves) {
            try {
                when (move.pending) {
                    "ADD" -> {
                        val created = api.addMove(move.toDto())
                        dao.deleteMove(move.id)
                        dao.upsertMoves(listOf(created.toMove().copy(videoPath = move.videoPath)))
                    }
                    "UPDATE" -> {
                        api.updateMove(move.id, move.toDto())
                        dao.updateMove(move.copy(pending = null))
                    }
                    "DELETE" -> {
                        api.deleteMove(move.id)
                        dao.deleteMove(move.id)
                    }
                }
                Log.d("MoveRepository", "Pushed ${move.pending} for move ${move.id}")
            } catch (e: IOException) {
                Log.w("MoveRepository", "Still offline, stopping push", e)
                return
            } catch (e: Exception) {
                Log.e("MoveRepository", "Could not push ${move.pending} for move ${move.id}", e)
            }
        }
    }
}
