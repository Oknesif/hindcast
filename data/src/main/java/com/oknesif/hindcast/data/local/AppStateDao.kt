package com.oknesif.hindcast.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppStateDao {
    @Query("SELECT selectedLocationId FROM app_state WHERE id = 0")
    fun observeSelectedId(): Flow<String?>

    @Upsert
    suspend fun upsert(state: AppStateEntity)
}
