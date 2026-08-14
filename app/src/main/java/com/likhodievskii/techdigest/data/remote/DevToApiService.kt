package com.likhodievskii.techdigest.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface DevToApiService {

    @GET("api/articles/search")
    suspend fun loadArticlesByQuery(
        @Query("q") query: String,
        @Query("top") daysBack : Int = 14
    ): List<DevToArticlesResponseDto>

}