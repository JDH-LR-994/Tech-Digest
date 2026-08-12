package com.likhodievskii.techdigest.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy.Companion.IGNORE
import androidx.room3.Query
import androidx.room3.Transaction
import com.likhodievskii.techdigest.data.local.dbmodel.SubscriptionsDbModel
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionsDao {

    @Query("SELECT * FROM subscriptions")
    fun getAllSubscriptions() : Flow<List<String>>

    @Insert(onConflict = IGNORE)
    suspend fun addSubscriptions(subscriptionsDbModel: SubscriptionsDbModel)

    @Delete
    @Transaction
    suspend fun removeSubscription(subscriptionsDbModel: SubscriptionsDbModel)
}