package com.example.juji.ui.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.juji.data.MoveRepository
import com.example.juji.model.Move
import com.example.juji.model.MoveFormState
import com.example.juji.ui.navigation.EditMoveRoute
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset

class EditMoveViewModel(savedStateHandle: SavedStateHandle): ViewModel(){

    private val id = savedStateHandle.toRoute<EditMoveRoute>().id
    private val repo = MoveRepository
    var form by mutableStateOf(toFormState(repo.getMoveById(id)))
        private set
    var saveError by mutableStateOf<String?>(null)
        private set

    var saved by mutableStateOf(false)
        private set

    private fun toFormState(move: Move?): MoveFormState{
        if (move == null) return MoveFormState()

        return MoveFormState(
            name = move.name,
            category = move.category,
            startPos = move.startingPosition ?: "",
            attempted = move.attempted,
            timesPracticed = if (move.timesPracticed == 0 ) "" else move.timesPracticed.toString()  ,
            proficiency = move.proficiency?.toString() ?: "",
            lastAttempt = move.lastAttempt,
            videoPath = move.videoPath
        )
    }

    fun updateForm(newForm: MoveFormState){
        form = newForm
    }

    fun updateLastAttempt(millis: Long?){
        if (millis != null) {
            val date = Instant.ofEpochMilli(millis)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
            form = form.copy(lastAttempt = date)
        }
    }

    fun saveMove(): Boolean{

        form = validate(form)

        if (hasErrors(form))
            return false

        val move = toMove(form, id)


        viewModelScope.launch {
            repo.updateMove(id,move)
                .onSuccess { saveError = null; saved = true }
                .onFailure { saveError = "Could not update move" }
        }
        return true
    }

}