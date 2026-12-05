package com.example.juji.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class MoveEventDto(
    val type: String,
    val move: MoveDto? = null,
    val id: Int? = null
)