package com.example.juji.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.juji.data.MoveRepository
import com.example.juji.ui.navigation.MoveDetailsRoute

class MoveDetailsViewModel(savedStateHandle: SavedStateHandle): ViewModel(){

    private val id = savedStateHandle.toRoute<MoveDetailsRoute>().id
    private val repo = MoveRepository
    val move = repo.getMoveById(id)

}