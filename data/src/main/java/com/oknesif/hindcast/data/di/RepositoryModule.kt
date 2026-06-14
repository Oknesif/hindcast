package com.oknesif.hindcast.data.di

import com.oknesif.hindcast.data.repository.LocationRepositoryImpl
import com.oknesif.hindcast.data.repository.WeatherRepositoryImpl
import com.oknesif.hindcast.domain.repository.LocationRepository
import com.oknesif.hindcast.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository
}
