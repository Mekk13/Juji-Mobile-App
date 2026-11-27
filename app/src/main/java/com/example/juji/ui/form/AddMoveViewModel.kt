package com.example.juji.ui.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.juji.data.MoveRepository
import com.example.juji.model.Move
import com.example.juji.model.MoveFormState
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset

class AddMoveViewModel : ViewModel(){

    private val repo = MoveRepository

    var form by mutableStateOf(MoveFormState())
        private set

    var saveError by mutableStateOf<String?>(null)
        private set

    var saved by mutableStateOf(false)
        private set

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

        val move = toMove(form)

        viewModelScope.launch{
            repo.addMove(move)
                .onSuccess { saveError = null; saved = true }
                .onFailure { saveError = "Could not add move" }
        }
        return true
    }
}