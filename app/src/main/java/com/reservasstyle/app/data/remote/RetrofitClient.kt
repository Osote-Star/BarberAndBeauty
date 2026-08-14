package com.reservasstyle.app.data.remote

import com.reservasstyle.app.data.session.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Construye el ApiService ya configurado con:
 *  - Logging (para ver requests/responses en Logcat mientras desarrollas)
 *  - AuthInterceptor (agrega el token JWT automáticamente si hay sesión)
 *
 * No se usa como singleton global suelto: lo instancia AppContainer una sola
 * vez por app, y desde ahí se reparte a los repositorios.
 *
 * IMPORTANTE: cambia BASE_URL según dónde estés corriendo la API (ApiReservasStyle):
 *  - Emulador Android + API en tu PC (perfil "http" de launchSettings.json,
 *    puerto 5158):            "http://10.0.2.2:5158/"
 *  - Dispositivo físico en la misma red que tu PC:
 *                              "http://<IP-de-tu-PC>:5158/"
 *  - API desplegada (ej. Render):
 *                              "https://tu-api.onrender.com/"
 */
object RetrofitClient {

    const val BASE_URL = "https://b4z1fhwq-10000.usw3.devtunnels.ms/"

    fun create(sessionManager: SessionManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
