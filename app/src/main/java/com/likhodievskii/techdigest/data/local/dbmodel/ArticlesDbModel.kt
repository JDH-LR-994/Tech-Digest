package com.likhodievskii.techdigest.data.local.dbmodel

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "articles",
    indices = [Index("topic")],
    primaryKeys = ["url", "topic"],
    foreignKeys = [ForeignKey(
        entity = SubscriptionsDbModel::class,
        parentColumns = ["topic"],
        childColumns = ["topic"],
        onDelete = ForeignKey.CASCADE,
    )]
)
data class ArticlesDbModel(
    val title: String,
    val topic: String,
    val description: String,
    val url: String,
    val publishedAt: Long,
    val imageUrl: String?
)