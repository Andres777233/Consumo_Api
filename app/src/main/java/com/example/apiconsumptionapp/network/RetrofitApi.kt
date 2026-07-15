package com.example.apiconsumptionapp.network

import com.example.apiconsumptionapp.model.Post
import retrofit2.http.GET
import retrofit2.http.Path

interface RetrofitApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun getPostById(@Path("id") id: Int): Post
}
