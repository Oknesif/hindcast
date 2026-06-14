package com.oknesif.hindcast.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.oknesif.hindcast.data.local.model.WeatherSnapshotCache

/** The last retrieved weather for a viewed city. `snapshot` is stored as JSON (see converter). */
@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityId: String,
    val snapshot: WeatherSnapshotCache,
    val fetchedAt: Long,
)
