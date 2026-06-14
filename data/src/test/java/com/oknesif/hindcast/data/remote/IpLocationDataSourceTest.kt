package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.data.remote.dto.IpLocationDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IpLocationDataSourceTest {

    private class FakeApi(
        private val dto: IpLocationDto? = null,
        private val error: Throwable? = null
    ) : IpLocationApi {
        override suspend fun lookup(): IpLocationDto = error?.let { throw it } ?: dto!!
    }

    @Test
    fun mapsSuccessfulLookupToCurrentLocationCity() = runTest {
        val api = FakeApi(
            IpLocationDto(
                success = true,
                latitude = 41.39,
                longitude = 2.17,
                city = "Barcelona",
                region = "Catalunya",
                country = "Spain"
            )
        )
        val city = IpLocationDataSource(api).currentLocation()
        val expected =
            City(City.CURRENT_LOCATION_ID, "Barcelona", "Catalunya", 41.39, 2.17, LocationSource.IP)
        assertEquals(expected, city)
    }

    @Test
    fun returnsNullWhenSuccessIsFalse() = runTest {
        val api = FakeApi(IpLocationDto(success = false))
        assertNull(IpLocationDataSource(api).currentLocation())
    }

    @Test
    fun returnsNullWhenCoordinatesMissing() = runTest {
        val api =
            FakeApi(IpLocationDto(success = true, latitude = null, longitude = null, city = "X"))
        assertNull(IpLocationDataSource(api).currentLocation())
    }

    @Test
    fun returnsNullOnNetworkError() = runTest {
        val api = FakeApi(error = RuntimeException("offline"))
        assertNull(IpLocationDataSource(api).currentLocation())
    }
}
