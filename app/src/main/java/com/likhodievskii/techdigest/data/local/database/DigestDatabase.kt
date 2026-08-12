package com.likhodievskii.techdigest.data.local.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.likhodievskii.techdigest.data.local.dao.ArticlesDao
import com.likhodievskii.techdigest.data.local.dao.FavoriteArticlesDao
import com.likhodievskii.techdigest.data.local.dao.SubscriptionsDao
import com.likhodievskii.techdigest.data.local.dbmodel.ArticlesDbModel
import com.likhodievskii.techdigest.data.local.dbmodel.FavoriteArticlesDbModel
import com.likhodievskii.techdigest.data.local.dbmodel.SubscriptionsDbModel

@Database(
    entities = [
        ArticlesDbModel::class,
        SubscriptionsDbModel::class,
        FavoriteArticlesDbModel::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DigestDatabase : RoomDatabase() {
    abstract fun getArticlesDao(): ArticlesDao
    abstract fun getFavoriteArticlesDao(): FavoriteArticlesDao
    abstract fun getSubscriptionsDao(): SubscriptionsDao
}