package com.likhodievskii.techdigest.data.remote


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DevToArticlesResponseDto(
    @SerialName("title")
    val title: String = "",
    @SerialName("description")
    val description: String = "",
    @SerialName("social_image")
    val socialImage : String = "",

    @SerialName("url")
    val url: String = "",

    @SerialName("published_timestamp")
    val publishedTimestamp: String = "",
)