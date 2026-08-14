package com.reservasstyle.wear.data

import com.reservasstyle.wear.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

data class WearDeviceRegistrationRequest(val token: String, val platform: String)

private interface WearDeviceService {
    @POST("api/devices/register") suspend fun register(@Body request: WearDeviceRegistrationRequest): Response<Unit>
    @DELETE("api/devices/register") suspend fun remove(@Header("Authorization") authorization: String, @Query("token") token: String): Response<Unit>
}

class WearDeviceApi(private val sessionStore: WearSessionStore) {
    private val service = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val request = chain.request().newBuilder().apply {
                sessionStore.get()?.let { addHeader("Authorization", "Bearer ${it.token}") }
            }.build()
            chain.proceed(request)
        }).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WearDeviceService::class.java)

    suspend fun register(token: String): Boolean = withContext(Dispatchers.IO) { service.register(WearDeviceRegistrationRequest(token, "wearos")).isSuccessful }
    suspend fun remove(token: String, jwt: String): Boolean = withContext(Dispatchers.IO) { service.remove("Bearer $jwt", token).isSuccessful }
}
