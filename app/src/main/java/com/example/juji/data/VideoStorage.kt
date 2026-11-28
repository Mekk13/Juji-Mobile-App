package com.example.juji.data

import android.content.Context
import android.net.Uri
import java.io.File

fun copyVideo(context: Context, uri: Uri): String {
    val file = File(context.filesDir, "video_${System.currentTimeMillis()}.mp4")
    val input = context.contentResolver.openInputStream(uri)
    input?.use { inStream ->
        file.outputStream().use { outStream ->
            inStream.copyTo(outStream)
        }
    }
    return file.absolutePath
}