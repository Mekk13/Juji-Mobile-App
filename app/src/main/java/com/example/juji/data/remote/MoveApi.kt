package com.example.juji.data.remote
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.serialization.json.Json

class MoveApi(
    private val httpClient: HttpClient
){

    private val json = Json{ignoreUnknownKeys = true}

    suspend fun listenForEvents(
        onConnected: suspend () -> Unit,
        onEvent: suspend (MoveEventDto) -> Unit
    ){
        httpClient.webSocket(WS_URL){
            onConnected()
            for (frame in incoming){
                if (frame is Frame.Text){
                    val decoded = json.decodeFromString<MoveEventDto>(frame.readText())
                    onEvent(decoded)
                }
            }
        }
    }
    suspend fun getMoves(): List<MoveDto>{
        return httpClient.get("moves").body()
    }

    suspend fun addMove(move : MoveDto): MoveDto{
        return httpClient.post("moves"){
            contentType(ContentType.Application.Json)
            setBody(move)
        }.body()
    }

    suspend fun updateMove(id: Int, newMove: MoveDto){
        httpClient.put("moves/$id"){
            contentType (ContentType.Application.Json)
            setBody(newMove)
        }
    }

    suspend fun deleteMove(id: Int){
        httpClient.delete("moves/$id")
    }
}