package com.reservasstyle.app.data.remote

import com.reservasstyle.app.data.remote.dto.CitaResponse
import com.reservasstyle.app.data.remote.dto.LoginRequest
import com.reservasstyle.app.data.remote.dto.LoginResponse
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.data.remote.dto.UsuarioResponse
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

/**
 * Endpoints consumidos de ApiReservasStyle.
 * Cada ruta está verificada contra los Controllers reales del backend
 * (AuthController, CitaController, ServiciosController).
 *
 * Todo lo de GET (lectura) ya está listo para usarse. Lo que falta para el
 * futuro son los formularios de creación/edición (POST/PUT) de cada pantalla,
 * cuyos endpoints ya existen en el backend y solo hay que declararlos aquí
 * cuando los necesites (se agregan siguiendo el mismo patrón que "login").
 */
interface ApiService {

    // ---------- AUTH ----------

    @POST("api/Auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/Auth/Usuarios")
    suspend fun getUsuarios(): Response<List<UsuarioResponse>>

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

    @GET("api/Cita")
    suspend fun getCitas(): Response<List<CitaResponse>>

    @GET("api/Cita/{id}")
    suspend fun getCitaById(@Path("id") id: Int): Response<CitaResponse>

    // El backend responde Ok("Cita eliminada") -> un JSON string, no un body vacío.
    @DELETE("api/Cita/{id}")
    suspend fun deleteCita(@Path("id") id: Int): Response<String>

    // Crear/editar cita (CitaDTO) se agregan cuando implementes el formulario:
    // @POST("api/Cita")
    // suspend fun crearCita(@Body dto: CitaRequest): Response<Unit>
    // @PUT("api/Cita/{id}")
    // suspend fun actualizarCita(@Path("id") id: Int, @Body dto: CitaRequest): Response<Unit>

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
