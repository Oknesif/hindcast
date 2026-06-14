package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.data.remote.dto.OpenMeteoResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit interface for the Open-Meteo Forecast API. Base URL: https://api.open-meteo.com/ */
interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,apparent_temperature,weather_code,is_day",
        @Query("hourly") hourly: String = "temperature_2m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("past_days") pastDays: Int = 1,
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponseDto
}
