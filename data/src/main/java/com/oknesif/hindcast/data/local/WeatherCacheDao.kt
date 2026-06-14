package com.oknesif.hindcast.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId")
    fun observe(cityId: String): Flow<WeatherCacheEntity?>

    @Upsert
    suspend fun upsert(entity: WeatherCacheEntity)
}
