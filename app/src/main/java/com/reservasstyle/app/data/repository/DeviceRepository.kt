package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.DeviceRegistrationRequest

class DeviceRepository(private val apiService: ApiService) {
    suspend fun register(token: String, platform: String): Boolean =
        apiService.registerDevice(DeviceRegistrationRequest(token, platform)).isSuccessful

    suspend fun unregister(token: String, jwt: String): Boolean =
        apiService.unregisterDevice("Bearer $jwt", token).isSuccessful
}
