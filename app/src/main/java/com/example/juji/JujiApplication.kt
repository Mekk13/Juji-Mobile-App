package com.example.juji

import android.app.Application
import com.example.juji.data.MoveRepository
import com.example.juji.data.db.JujiDatabase
import com.example.juji.data.remote.MoveApi
import com.example.juji.data.remote.createHttpClient
import io.ktor.client.engine.okhttp.OkHttp

class JujiApplication : Application() {

    override fun onCreate(){
        super.onCreate()
        val db : JujiDatabase = JujiDatabase.getDatabase(this)
        MoveRepository.dao = db.dao
        MoveRepository.api = MoveApi(createHttpClient(OkHttp.create()))
        MoveRepository.start()
    }


}