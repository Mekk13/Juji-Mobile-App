package com.example.juji.data.remote

import com.example.juji.model.Move
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class MoveApi(
    private val httpClient: HttpClient
){
    suspend fun getMoves(): List<Move>{
        httpClient.get(
            urlString = ""
        )
    }
}