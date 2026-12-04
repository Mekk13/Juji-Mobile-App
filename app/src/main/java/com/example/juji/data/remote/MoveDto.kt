package com.example.juji.data.remote

import com.example.juji.model.Category
import com.example.juji.model.Move
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class MoveDto(
    val id: Int = 0,
    val name: String,
    val category: Category,
    val startingPosition: String? = null,
    val attempted: Boolean = false,
    val lastAttempt: String? = null,
    val timesPracticed: Int = 0,
    val proficiency: Int? = null
)


fun MoveDto.toMove(): Move {
    return Move(
        id = id,
        name = name,
        category = category,
        startingPosition = startingPosition,
        attempted = attempted,
        lastAttempt = lastAttempt?.let { LocalDate.parse(it) },
        timesPracticed = timesPracticed,
        proficiency = proficiency
    )
}

fun Move.toDto(): MoveDto {
    return MoveDto(
        id = id,
        name = name,
        category = category,
        startingPosition = startingPosition,
        attempted = attempted,
        lastAttempt = lastAttempt?.toString(),
        timesPracticed = timesPracticed,
        proficiency = proficiency
    )
}