package com.example.plugins

import com.example.data.MoveRepository
import com.example.model.Move
import com.example.model.MoveEvent
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import kotlinx.serialization.json.Json

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, World!")
        }
        get("/moves"){
            val moves = MoveRepository.getAll()
            if (moves == null){
                call.respond(HttpStatusCode.InternalServerError)
            }
            else
                call.respond(moves)
        }
        post("/moves"){
            val move = call.receive<Move>()
            val created = MoveRepository.add(move)
            if (created == null){
                call.respond(HttpStatusCode.InternalServerError)
                return@post
            }
            MoveUpdates.broadcast(Json.encodeToString(MoveEvent("created", move = created)))
            call.respond(HttpStatusCode.Created, created)
        }
        put("/moves/{id}"){
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null){
                call.respond(HttpStatusCode.BadRequest)
                return@put
            }
            val newMove = call.receive<Move>()
            val updated = MoveRepository.update(id, newMove)
            if (!updated){
                call.respond(HttpStatusCode.NotFound)
                return@put
            }
            MoveUpdates.broadcast(Json.encodeToString(MoveEvent("updated", move = newMove.copy(id = id))))
            call.respond(HttpStatusCode.OK)

        }
        delete("/moves/{id}"){
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null){
                call.respond(HttpStatusCode.BadRequest)
                return@delete
            }
            val deleted = MoveRepository.delete(id)
            if (!deleted){
                call.respond(HttpStatusCode.NotFound)
                return@delete
            }
            MoveUpdates.broadcast(Json.encodeToString(MoveEvent("deleted", id = id)))
            call.respond(HttpStatusCode.OK)
        }
        webSocket("/moves/updates") { // websocketSession
            MoveUpdates.sessions.add(this)
            try{
                for (frame in incoming){}
            } finally {
                MoveUpdates.sessions.remove(this)
            }
        }
        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }
    }
}