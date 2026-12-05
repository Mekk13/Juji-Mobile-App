package com.example.plugins

import com.example.data.MovesTable
import io.ktor.server.application.Application
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureDatabase() {
    Database.connect("jdbc:sqlite:juji.db", driver = "org.sqlite.JDBC")
    transaction {
        SchemaUtils.create(MovesTable)
    }
}