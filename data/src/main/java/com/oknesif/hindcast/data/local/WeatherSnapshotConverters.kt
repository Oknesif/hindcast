package com.oknesif.hindcast.data.local

import androidx.room.TypeConverter
import com.oknesif.hindcast.data.local.model.WeatherSnapshotCache
import kotlinx.serialization.json.Json

/** Stores a [WeatherSnapshotCache] as a JSON string column in Room. */
class WeatherSnapshotConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromSnapshot(snapshot: WeatherSnapshotCache): String =
        json.encodeToString(WeatherSnapshotCache.serializer(), snapshot)

    @TypeConverter
    fun toSnapshot(value: String): WeatherSnapshotCache =
        json.decodeFromString(WeatherSnapshotCache.serializer(), value)
}
