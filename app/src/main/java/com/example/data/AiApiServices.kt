package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiApiService {
  @GET("v1beta/models")
  suspend fun listModels(
    @Header("x-goog-api-key") apiKey: String,
    @Query("pageSize") pageSize: Int = 50,
  ): Response<GeminiModelsResponse>

  @POST("v1beta/models/{model}:generateContent")
  suspend fun generateContent(
    @Path("model") model: String,
    @Header("x-goog-api-key") apiKey: String,
    @Body request: GeminiGenerateRequest,
  ): Response<GeminiGenerateResponse>
}

interface OpenAiApiService {
  @POST("v1/chat/completions")
  suspend fun createChatCompletion(
    @Header("Authorization") authorization: String,
    @Body request: OpenAiChatRequest,
  ): Response<OpenAiChatResponse>
}

object AiNetworkClient {
  val moshi: Moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(25, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(25, TimeUnit.SECONDS)
      .build()
  }

  val geminiService: GeminiApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://generativelanguage.googleapis.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(GeminiApiService::class.java)
  }

  val openAiService: OpenAiApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.openai.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(OpenAiApiService::class.java)
  }
}
