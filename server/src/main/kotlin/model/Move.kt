package com.example.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class Move(
    val id: Int = 0,
    val name: String,
    val category: Category,
    val startingPosition: String? = null,
    val attempted: Boolean = false,
    val lastAttempt: String? = null,
    val timesPracticed: Int = 0,
    val proficiency: Int? = null,
    val videoPath: String? = null
)
