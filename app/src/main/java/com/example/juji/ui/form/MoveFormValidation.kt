package com.example.juji.ui.form

import com.example.juji.model.Move
import com.example.juji.model.MoveFormState
import java.time.LocalDate

fun validate(form: MoveFormState): MoveFormState{

    val nameError = if(form.name.isBlank()) "Name is required" else null
    val categoryError = if (form.category == null) "Category is required" else null

    val times = form.timesPracticed.toIntOrNull()
    val timesPracticedError =
        if (form.attempted && form.timesPracticed.isNotBlank() && (times == null || times < 1)) "Enter a whole number, at least 1" else null

    val proficiency = form.proficiency.toIntOrNull()
    val proficiencyError =
        if (form.attempted && form.proficiency.isNotBlank() && (proficiency == null || proficiency !in 1..10)) "Enter a whole number from 1 to 10" else null

    val lastAttempt = form.lastAttempt
    val lastAttemptError =
        if (form.attempted && lastAttempt != null && lastAttempt.isAfter(LocalDate.now())) "Date can't be in the future" else null

    return form.copy(
        nameError = nameError,
        categoryError = categoryError,
        timesPracticedError = timesPracticedError,
        proficiencyError = proficiencyError,
        lastAttemptError = lastAttemptError
    )
}

fun toMove(form: MoveFormState, id: Int = 0): Move {
    return Move(
        id = id,
        name = form.name.trim(),
        category = form.category!!,
        startingPosition = form.startPos.trim().ifBlank { null },
        attempted = form.attempted,
        lastAttempt = if (form.attempted) form.lastAttempt else null,
        timesPracticed = if (form.attempted) form.timesPracticed.toIntOrNull() ?: 0 else 0,
        proficiency = if (form.attempted) form.proficiency.toIntOrNull() else null,
        videoPath = form.videoPath
    )
}

fun hasErrors(form: MoveFormState): Boolean {
    return form.nameError != null || form.categoryError != null || form.timesPracticedError != null ||
            form.proficiencyError != null || form.lastAttemptError != null
}