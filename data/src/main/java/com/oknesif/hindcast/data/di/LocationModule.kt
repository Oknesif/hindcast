package com.oknesif.hindcast.data.di

import com.oknesif.hindcast.data.location.AndroidLocationGeocoder
import com.oknesif.hindcast.data.location.LocationGeocoder
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationProvidersModule {

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemUTC()
}

@Module
@InstallIn(SingletonComponent::class)
interface LocationBindingsModule {

    @Binds
    fun bindGeocoder(impl: AndroidLocationGeocoder): LocationGeocoder
}
