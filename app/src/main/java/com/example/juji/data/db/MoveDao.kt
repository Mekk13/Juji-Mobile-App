package com.example.juji.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import com.example.juji.model.Move
import kotlinx.coroutines.flow.Flow

@Dao
interface MoveDao {

    @Query("SELECT * FROM Move WHERE pending IS NULL OR pending != 'DELETE' ")
    fun getAllMoves(): Flow<List<Move>>

    @Insert
    suspend fun insertMove(move: Move)

    @Update
    suspend fun updateMove(newMove: Move)

    @Query("DELETE FROM Move WHERE id = :id ")
    suspend fun deleteMove(id: Int)

    @Upsert
    suspend fun upsertMoves(moves: List<Move>)

    @Query("SELECT * FROM Move WHERE id = :id")
    suspend fun getMoveById(id: Int): Move?

    @Query("SELECT * FROM Move Where pending IS NOT NULL")
    suspend fun getPendingMoves(): List<Move>

    @Query("SELECT MIN(id) FROM Move")
    suspend fun getMinId(): Int?
}