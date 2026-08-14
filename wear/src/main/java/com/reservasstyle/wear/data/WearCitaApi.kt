package com.reservasstyle.wear.data

import com.reservasstyle.wear.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

data class WearCitaResponse(
    val idCita: Int,
    val idCliente: Int,
    val idEmpleado: Int,
    val idServicioSucursal: Int,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val estado: String?
)

private interface WearCitaService {
    @GET("api/Cita") suspend fun getCitas(): retrofit2.Response<List<WearCitaResponse>>
    @PATCH("api/Cita/{id}/aceptar") suspend fun aceptar(@Path("id") id: Int): retrofit2.Response<Unit>
    @PATCH("api/Cita/{id}/declinar") suspend fun declinar(@Path("id") id: Int): retrofit2.Response<Unit>
}

class WearCitaApi(private val sessions: WearSessionStore) {
    private val service = Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
        .client(OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val request = chain.request().newBuilder().apply {
                sessions.get()?.let { addHeader("Authorization", "Bearer ${it.token}") }
            }.build()
            chain.proceed(request)
        }).build())
        .addConverterFactory(GsonConverterFactory.create()).build().create(WearCitaService::class.java)

    suspend fun getCitas(): Result<List<WearCitaResponse>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = service.getCitas()
            if (!response.isSuccessful) error("No se pudieron cargar las citas (${response.code()})")
            response.body().orEmpty()
        }
    }

    suspend fun cambiarEstado(id: Int, aceptar: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = if (aceptar) service.aceptar(id) else service.declinar(id)
            if (!response.isSuccessful) error("No se pudo actualizar la cita (${response.code()})")
        }
    }
}
