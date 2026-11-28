package com.example.juji.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object MoveListRoute

@Serializable
object AddMoveRoute

@Serializable
data class EditMoveRoute(val id: Int)

@Serializable
data class MoveDetailsRoute(val id: Int)


