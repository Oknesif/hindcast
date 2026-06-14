package com.oknesif.hindcast.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getById(id: String): CityEntity?

    /** Observes a single row by id (used for the persisted current-location slot). */
    @Query("SELECT * FROM cities WHERE id = :id")
    fun observeById(id: String): Flow<CityEntity?>

    @Upsert
    suspend fun upsert(city: CityEntity)

    @Query("DELETE FROM cities WHERE id = :id")
    suspend fun deleteById(id: String)
}
