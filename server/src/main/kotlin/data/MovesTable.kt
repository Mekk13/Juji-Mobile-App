package com.example.data

import com.example.model.Category
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object MovesTable : IntIdTable("moves") {
    val name = varchar("name", 100)
    val category = enumerationByName("category", 50, Category::class)
    val startingPosition = varchar("starting_position", 100).nullable()
    val attempted = bool("attempted").default(false)
    val lastAttempt = varchar("last_attempt", 20).nullable()
    val timesPracticed = integer("times_practiced").default(0)
    val proficiency = integer("proficiency").nullable()
}