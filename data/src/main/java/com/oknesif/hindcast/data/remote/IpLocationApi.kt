package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.data.remote.dto.IpLocationDto
import retrofit2.http.GET

/** ipwho.is IP-geolocation API. Base URL: https://ipwho.is/ — the root path returns the caller's IP info. */
interface IpLocationApi {
    @GET("/")
    suspend fun lookup(): IpLocationDto
}
