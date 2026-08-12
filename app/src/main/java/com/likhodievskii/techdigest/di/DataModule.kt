package com.likhodievskii.techdigest.di

import android.content.Context
import androidx.room3.Room
import com.likhodievskii.techdigest.data.local.database.DigestDatabase
import com.likhodievskii.techdigest.data.remote.DevToApiService
import com.likhodievskii.techdigest.data.repository.DigestRepositoryImpl
import com.likhodievskii.techdigest.data.repository.FavoriteRepositoryImpl
import com.likhodievskii.techdigest.domain.repository.DigestRepository
import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    @Singleton
    fun bindDigestRepository(
        repository: DigestRepositoryImpl
    ): DigestRepository

    @Binds
    @Singleton
    fun bindFavoriteRepository(
        repository: FavoriteRepositoryImpl
    ): FavoriteRepository

    companion object {

        @Provides
        @Singleton
        fun provideJson() =
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

        @Provides
        @Singleton
        fun provideConverterFactory(
            json: Json
        ) = json.asConverterFactory(
            "application/json".toMediaType()
        )

        @Provides
        @Singleton
        fun provideRetrofit(
            converter: Converter.Factory
        ): Retrofit = Retrofit.Builder()
            .baseUrl(DEV_TO_BASE_URL)
            .addConverterFactory(converter)
            .build()

        @Provides
        @Singleton
        fun provideDevToApiService(
            retrofit: Retrofit
        ): DevToApiService = retrofit.create(DevToApiService::class.java)


        @Provides
        @Singleton
        fun provideDigestDatabase(
            @ApplicationContext context: Context
        ): DigestDatabase = Room.databaseBuilder(
            context = context,
            klass = DigestDatabase::class.java,
            name = "digest.db"
        ).build()

        @Provides
        @Singleton
        fun provideArticlesDao(
            database: DigestDatabase
        ) = database.getArticlesDao()

        @Provides
        @Singleton
        fun provideFavoriteArticlesDao(
            database: DigestDatabase
        ) = database.getFavoriteArticlesDao()

        @Provides
        @Singleton
        fun provideSubscriptionsDao(
            database: DigestDatabase
        ) = database.getSubscriptionsDao()

        const val DEV_TO_BASE_URL = "https://dev.to/"
    }
}