package cl.duoc.mpazneb.data.repository

import cl.duoc.mpazneb.data.remote.aModelo
import cl.duoc.mpazneb.data.remote.api.UsuarioApi
import cl.duoc.mpazneb.data.remote.dto.EstadoRequest
import cl.duoc.mpazneb.data.remote.dto.LoginRequest
import cl.duoc.mpazneb.data.remote.dto.PerfilRequest
import cl.duoc.mpazneb.data.remote.dto.RecuperarRequest
import cl.duoc.mpazneb.data.remote.dto.RegistroRequest
import cl.duoc.mpazneb.data.remote.dto.UsuarioRequest
import cl.duoc.mpazneb.data.remote.nuloSiNoExiste
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.model.Usuario
import retrofit2.HttpException

// Único punto de acceso a los usuarios. El ViewModel no sabe si los datos vienen de internet o de otro lado.
class UsuarioRepository(private val api: UsuarioApi) {

    // Devuelve null si el alias o la contraseña no coinciden (el microservicio responde 401).
    // Si la cuenta está pendiente o desactivada (403) el error sigue hacia el ViewModel con su mensaje.
    suspend fun login(alias: String, clave: String): Usuario? =
        try {
            api.login(LoginRequest(alias, clave)).aModelo()
        } catch (e: HttpException) {
            if (e.code() == 401) null else throw e
        }

    suspend fun buscarPorId(id: Long): Usuario? =
        nuloSiNoExiste { api.buscar(id) }?.aModelo()

    suspend fun listarPorPerfil(perfil: Perfil): List<Usuario> =
        api.listar(perfil.clave).map { it.aModelo() }

    suspend fun listarTodos(): List<Usuario> =
        api.listar(null).map { it.aModelo() }

    suspend fun registrarAcceso(id: Long): Usuario =
        api.registrarAcceso(id).aModelo()

    // Registro: la cuenta queda pendiente hasta que el administrador la apruebe
    suspend fun registrar(alias: String, clave: String, perfil: Perfil, palabraClave: String): Usuario =
        api.registrar(RegistroRequest(alias, clave, perfil.clave, palabraClave)).aModelo()

    // Devuelve el mensaje de confirmación del microservicio
    suspend fun recuperarClave(alias: String, palabraClave: String, nuevaClave: String): String =
        api.recuperarClave(RecuperarRequest(alias, palabraClave, nuevaClave)).mensaje

    // Campos vacíos = no se cambian (se envían como null)
    suspend fun actualizarPerfil(
        id: Long,
        alias: String,
        claveActual: String,
        nuevaClave: String,
        nuevaPalabraClave: String
    ): Usuario {
        val datos = PerfilRequest(
            alias = alias,
            claveActual = claveActual,
            nuevaClave = nuevaClave.ifBlank { null },
            nuevaPalabraClave = nuevaPalabraClave.ifBlank { null }
        )
        return api.actualizarPerfil(id, datos).aModelo()
    }

    suspend fun cambiarEstado(id: Long, activo: Boolean): Usuario =
        api.cambiarEstado(id, EstadoRequest(activo)).aModelo()

    suspend fun crearEstudiante(alias: String): Usuario =
        api.crear(UsuarioRequest(alias, null, Perfil.Estudiante.clave, true)).aModelo()

    suspend fun eliminar(id: Long) = api.eliminar(id)
}
