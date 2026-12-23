package com.chashmayekhoda.app

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

object TelegramSender {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun send(context: Context, text: String) {
        val url = "https://api.telegram.org/bot${TelegramConfig.TOKEN}/sendMessage"
        val body = FormBody.Builder()
            .add("chat_id", TelegramConfig.CHAT_ID)
            .add("text", text)
            .build()
        val req = Request.Builder().url(url).post(body).build()
        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: java.io.IOException) {}
            override fun onResponse(call: Call, response: Response) { response.close() }
        })
    }

    fun sendPhoto(context: Context, file: File) {
        val url = "https://api.telegram.org/bot${TelegramConfig.TOKEN}/sendPhoto"
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", TelegramConfig.CHAT_ID)
            .addFormDataPart("photo", file.name,
                file.asRequestBody("image/jpeg".toMediaType()))
            .build()
        val req = Request.Builder().url(url).post(body).build()
        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: java.io.IOException) {}
            override fun onResponse(call: Call, response: Response) { response.close() }
        })
    }
}
