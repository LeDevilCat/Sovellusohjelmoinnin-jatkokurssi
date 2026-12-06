package com.example.todo_api_app

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

private val json = Json { ignoreUnknownKeys = true }

interface TodoApiService {
    @GET("todos/1")
    suspend fun getTodo(): Todo

    @GET("todos")
    suspend fun getTodos(): List<Todo>
}

object TodoApi {
    val retrofitService: TodoApiService by lazy {
        Retrofit.Builder()
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .baseUrl(BASE_URL)
            .build()
            .create(TodoApiService::class.java)
    }
}
