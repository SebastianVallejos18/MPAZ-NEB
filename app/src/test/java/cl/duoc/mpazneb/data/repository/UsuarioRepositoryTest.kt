package cl.duoc.mpazneb.data.repository

import cl.duoc.mpazneb.data.remote.api.UsuarioApi
import cl.duoc.mpazneb.data.remote.dto.EstadoRequest
import cl.duoc.mpazneb.data.remote.dto.LoginRequest
import cl.duoc.mpazneb.data.remote.dto.MensajeDto
import cl.duoc.mpazneb.data.remote.dto.PerfilRequest
import cl.duoc.mpazneb.data.remote.dto.RecuperarRequest
import cl.duoc.mpazneb.data.remote.dto.RegistroRequest
import cl.duoc.mpazneb.data.remote.dto.UsuarioRequest
import cl.duoc.mpazneb.data.remote.dto.UsuarioDto
import cl.duoc.mpazneb.errorHttp
import cl.duoc.mpazneb.model.Perfil
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException

class UsuarioRepositoryTest {

    // Mock de la interfaz de Retrofit: no se conecta a ningún microservicio
    private val api = mockk<UsuarioApi>()
    private val repositorio = UsuarioRepository(api)

    private val dtoAsistente = UsuarioDto(id = 2, alias = "asistente1", perfil = "ASISTENTE")

    @Test
    fun `login correcto devuelve el usuario`() = runTest {
        coEvery { api.login(LoginRequest("asistente1", "asist123")) } returns dtoAsistente

        val usuario = repositorio.login("asistente1", "asist123")

        assertEquals("asistente1", usuario?.alias)
        assertEquals(Perfil.Asistente, usuario?.perfil)
    }

    @Test
    fun `login con 401 devuelve null`() = runTest {
        coEvery { api.login(any()) } throws errorHttp(401, "")
        assertNull(repositorio.login("asistente1", "malaclave"))
    }

    @Test(expected = HttpException::class)
    fun `login con error del servidor se relanza`() = runTest {
        coEvery { api.login(any()) } throws errorHttp(500)
        repositorio.login("asistente1", "asist123")
    }

    @Test
    fun `buscar por id devuelve null si no existe`() = runTest {
        coEvery { api.buscar(2) } returns dtoAsistente
        coEvery { api.buscar(99) } throws errorHttp(404)

        assertEquals("asistente1", repositorio.buscarPorId(2)?.alias)
        assertNull(repositorio.buscarPorId(99))
    }

    @Test
    fun `listar por perfil envia la clave del perfil`() = runTest {
        coEvery { api.listar("ESTUDIANTE") } returns listOf(
            UsuarioDto(id = 3, alias = "estudiante1", perfil = "ESTUDIANTE"),
            UsuarioDto(id = 4, alias = "estudiante2", perfil = "ESTUDIANTE")
        )

        val estudiantes = repositorio.listarPorPerfil(Perfil.Estudiante)

        assertEquals(2, estudiantes.size)
        coVerify { api.listar("ESTUDIANTE") }
    }

    @Test
    fun `login con cuenta pendiente 403 se relanza con su mensaje`() = runTest {
        coEvery { api.login(any()) } throws errorHttp(403)
        try {
            repositorio.login("docente2", "clave123")
            fail("Debía lanzar HttpException")
        } catch (e: HttpException) {
            assertEquals(403, e.code())
        }
    }

    @Test
    fun `registrar envia el perfil como texto`() = runTest {
        val esperado = RegistroRequest("docente2", "clave123", "DOCENTE", "colegio")
        coEvery { api.registrar(esperado) } returns
                UsuarioDto(id = 7, alias = "docente2", perfil = "DOCENTE", activo = false)

        val usuario = repositorio.registrar("docente2", "clave123", Perfil.Docente, "colegio")

        assertEquals(Perfil.Docente, usuario.perfil)
        assertFalse(usuario.activo)
    }

    @Test
    fun `recuperar clave devuelve el mensaje del servidor`() = runTest {
        coEvery { api.recuperarClave(RecuperarRequest("admin", "marcelapaz", "nueva123")) } returns
                MensajeDto("Contraseña actualizada")
        assertEquals("Contraseña actualizada", repositorio.recuperarClave("admin", "marcelapaz", "nueva123"))
    }

    @Test
    fun `actualizar perfil envia null en los campos vacios`() = runTest {
        val esperado = PerfilRequest("admin2", "admin123", null, null)
        coEvery { api.actualizarPerfil(1, esperado) } returns
                UsuarioDto(id = 1, alias = "admin2", perfil = "ADMINISTRADOR")

        val usuario = repositorio.actualizarPerfil(1, "admin2", "admin123", "", " ")

        assertEquals("admin2", usuario.alias)
        coVerify { api.actualizarPerfil(1, esperado) }
    }

    @Test
    fun `cambiar estado crear estudiante listar todos y eliminar`() = runTest {
        coEvery { api.cambiarEstado(7, EstadoRequest(true)) } returns
                UsuarioDto(id = 7, alias = "docente2", perfil = "DOCENTE", activo = true)
        coEvery { api.crear(UsuarioRequest("estudiante4", null, "ESTUDIANTE", true)) } returns
                UsuarioDto(id = 8, alias = "estudiante4", perfil = "ESTUDIANTE")
        coEvery { api.listar(null) } returns listOf(dtoAsistente)
        coEvery { api.eliminar(8) } returns Unit

        assertEquals(true, repositorio.cambiarEstado(7, true).activo)
        assertEquals(Perfil.Estudiante, repositorio.crearEstudiante("estudiante4").perfil)
        assertEquals(1, repositorio.listarTodos().size)
        repositorio.eliminar(8)
        coVerify { api.eliminar(8) }
    }

    @Test
    fun `registrar acceso llama al endpoint de acceso`() = runTest {
        coEvery { api.registrarAcceso(3) } returns UsuarioDto(id = 3, alias = "estudiante1", perfil = "ESTUDIANTE", ultimoAcceso = 123)
        assertEquals(123L, repositorio.registrarAcceso(3).ultimoAcceso)
    }
}
