package com.lautung.deepseek_fake.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("v1/chat/completions")
    suspend fun sendMessage(
        @Body request: ChatRequest
    ): Response<ChatResponse>

    @POST("v1/chat/completions")
    suspend fun sendMessageStream(
        @Body request: ChatRequest
    ): Response<ResponseBody>
}
