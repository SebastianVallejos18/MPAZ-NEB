package cl.duoc.mpazneb.data.remote.api

import cl.duoc.mpazneb.data.remote.dto.EstadoRequest
import cl.duoc.mpazneb.data.remote.dto.LoginRequest
import cl.duoc.mpazneb.data.remote.dto.MensajeDto
import cl.duoc.mpazneb.data.remote.dto.PerfilRequest
import cl.duoc.mpazneb.data.remote.dto.RecuperarRequest
import cl.duoc.mpazneb.data.remote.dto.RegistroRequest
import cl.duoc.mpazneb.data.remote.dto.UsuarioDto
import cl.duoc.mpazneb.data.remote.dto.UsuarioRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints del microservicio ms-usuarios (puerto 8081)
interface UsuarioApi {

    @POST("api/usuarios/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioDto

    @GET("api/usuarios")
    suspend fun listar(@Query("perfil") perfil: String?): List<UsuarioDto>

    @GET("api/usuarios/{id}")
    suspend fun buscar(@Path("id") id: Long): UsuarioDto

    @PATCH("api/usuarios/{id}/acceso")
    suspend fun registrarAcceso(@Path("id") id: Long): UsuarioDto

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioDto

    @POST("api/usuarios/recuperar")
    suspend fun recuperarClave(@Body datos: RecuperarRequest): MensajeDto

    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilRequest): UsuarioDto

    @PATCH("api/usuarios/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body datos: EstadoRequest): UsuarioDto

    @POST("api/usuarios")
    suspend fun crear(@Body datos: UsuarioRequest): UsuarioDto

    // 204 sin cuerpo: se usa Unit
    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}
