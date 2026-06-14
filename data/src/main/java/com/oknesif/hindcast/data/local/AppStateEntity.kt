package com.oknesif.hindcast.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single pinned row (id = 0) holding the selected location id. */
@Entity(tableName = "app_state")
data class AppStateEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val selectedLocationId: String?,
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
