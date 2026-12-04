package com.example.plugins

import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.Frame
import java.util.concurrent.ConcurrentHashMap

object MoveUpdates {
    val sessions = ConcurrentHashMap.newKeySet<DefaultWebSocketServerSession>()

    suspend fun broadcast(message: String) {
        for (session in sessions){
            session.send(Frame.Text(message))
        }
    }
}