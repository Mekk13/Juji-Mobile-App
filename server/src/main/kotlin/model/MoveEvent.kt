package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class MoveEvent(
    val type: String, // created deleted updated
    val move: Move? = null,
    val id: Int? = null
) {
}