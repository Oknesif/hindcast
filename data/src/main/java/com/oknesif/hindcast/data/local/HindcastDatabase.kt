package com.oknesif.hindcast.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [CityEntity::class, AppStateEntity::class, WeatherCacheEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(WeatherSnapshotConverters::class)
abstract class HindcastDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun appStateDao(): AppStateDao
    abstract fun weatherCacheDao(): WeatherCacheDao
}
