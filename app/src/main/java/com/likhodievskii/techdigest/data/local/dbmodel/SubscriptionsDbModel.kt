package com.likhodievskii.techdigest.data.local.dbmodel

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "subscriptions")
data class SubscriptionsDbModel(
    @PrimaryKey
    val topic: String
)