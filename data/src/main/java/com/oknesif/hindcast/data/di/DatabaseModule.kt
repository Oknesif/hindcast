package com.oknesif.hindcast.data.di

import android.content.Context
import androidx.room.Room
import com.oknesif.hindcast.data.local.AppStateDao
import com.oknesif.hindcast.data.local.CityDao
import com.oknesif.hindcast.data.local.HindcastDatabase
import com.oknesif.hindcast.data.local.WeatherCacheDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HindcastDatabase =
        Room.databaseBuilder(context, HindcastDatabase::class.java, "hindcast.db").build()

    @Provides
    @Singleton
    fun provideCityDao(db: HindcastDatabase): CityDao = db.cityDao()

    @Provides
    @Singleton
    fun provideAppStateDao(db: HindcastDatabase): AppStateDao = db.appStateDao()

    @Provides
    @Singleton
    fun provideWeatherCacheDao(db: HindcastDatabase): WeatherCacheDao = db.weatherCacheDao()
}
