package com.example.juji.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import kotlinx.serialization.json.Json
import io.ktor.serialization.kotlinx.json.json

fun createHttpClient(engine: HttpClientEngine): HttpClient {

    return HttpClient(engine){
        defaultRequest {
            url(BASE_URL)
        }
        expectSuccess = true
        install(Logging){
            level = LogLevel.ALL
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 3000
        }
        install(ContentNegotiation){
            json(
                json = Json{
                    // if the api responds with json fields that the client does not know they are ignored no crash
                    ignoreUnknownKeys = true
                }
            )
        }
        install(WebSockets)
    }
}