package com.reservasstyle.app.data.remote

import com.reservasstyle.app.data.remote.dto.CitaRequest
import com.reservasstyle.app.data.remote.dto.CitaResponse
import com.reservasstyle.app.data.remote.dto.LoginRequest
import com.reservasstyle.app.data.remote.dto.LoginResponse
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.data.remote.dto.UsuarioResponse
import com.reservasstyle.app.data.remote.dto.DeviceRegistrationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part

interface ApiService {
    @POST("api/devices/register")
    suspend fun registerDevice(@Body request: DeviceRegistrationRequest): Response<Unit>

    @DELETE("api/devices/register")
    suspend fun unregisterDevice(
        @retrofit2.http.Header("Authorization") authorization: String,
        @retrofit2.http.Query("token") token: String
    ): Response<Unit>

    // ---------- AUTH ----------

    @POST("api/Auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/Auth/Usuarios")
    suspend fun getUsuarios(): Response<List<UsuarioResponse>>

    @GET("api/Auth/empleados-asignables")
    suspend fun getEmpleadosAsignables(): Response<List<UsuarioResponse>>

    @Multipart
    @POST("api/Auth/register")
    suspend fun register(
        @Part("Nombre") nombre: RequestBody,
        @Part("Apellido") apellido: RequestBody,
        @Part("Email") email: RequestBody,
        @Part("Password") password: RequestBody,
        @Part("IdRol") idRol: RequestBody,
        @Part("Telefono") telefono: RequestBody?,
        @Part foto: MultipartBody.Part?
    ): Response<Unit>

    // ---------- CITAS ----------

// ---------- CITAS ----------

    @GET("api/Cita")
    suspend fun getCitas(): Response<List<CitaResponse>>

    @GET("api/Cita/{id}")
    suspend fun getCitaById(@Path("id") id: Int): Response<CitaResponse>

    @DELETE("api/Cita/{id}")
    suspend fun deleteCita(@Path("id") id: Int): Response<String>

    // 1. DESCOMENTAR ESTA LÍNEA (Asegúrate de importar CitaRequest)
    @POST("api/Cita")
    suspend fun crearCita(@Body dto: CitaRequest): Response<Unit>

    @GET("api/Cita/horarios-disponibles")
    suspend fun getHorariosDisponibles(
        @retrofit2.http.Query("empleadoId") empleadoId: Int,
        @retrofit2.http.Query("servicioSucursalId") servicioSucursalId: Int,
        @retrofit2.http.Query("fecha") fecha: String
    ): Response<List<String>>

    @retrofit2.http.PATCH("api/Cita/{id}/aceptar")
    suspend fun aceptarCita(@Path("id") id: Int): Response<Unit>

    @retrofit2.http.PATCH("api/Cita/{id}/declinar")
    suspend fun declinarCita(@Path("id") id: Int): Response<Unit>

    // ---------- SERVICIOS ----------

    @GET("api/Servicios/detalle")
    suspend fun getServiciosDetalle(): Response<List<ServicioDetalleResponse>>

    // ServiciosController.Eliminar responde Ok() con body vacío (a diferencia de
    // Cita, que responde un mensaje). Para consumirlo, declara el retorno como
    // Response<Unit> y agrega .addCallAdapterFactory / maneja el 200 vacío, o
    // simplemente ignora el body y valida solo response.isSuccessful():
    // @DELETE("api/Servicios/{id}")
    // suspend fun deleteServicio(@Path("id") id: Int): Response<Unit>

    // Crear/editar servicio usa multipart (ServicioCreateDto + imagen), se agrega
    // cuando implementes ese formulario, siguiendo el mismo patrón de "register".
}
