package com.oknesif.hindcast.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource

/** A persisted saved city. Only SAVED cities live in this table (the current location is live). */
@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
)

fun CityEntity.toCity(): City =
    City(id, name, region, latitude, longitude, LocationSource.SAVED)

fun City.toEntity(): CityEntity =
    CityEntity(id, name, region, latitude, longitude)
