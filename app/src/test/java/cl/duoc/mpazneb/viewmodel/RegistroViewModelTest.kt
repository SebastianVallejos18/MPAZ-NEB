package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.errorHttp
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.util.MENSAJE_SIN_CONEXION
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class RegistroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = RegistroViewModel(repositorio)

    private fun completar(confirmacion: String = "clave123") {
        viewModel.onAliasChange("docente2")
        viewModel.onPerfilChange(Perfil.Docente)
        viewModel.onClaveChange("clave123")
        viewModel.onConfirmacionChange(confirmacion)
        viewModel.onPalabraClaveChange("colegio")
    }

    @Test
    fun `solo ofrece los perfiles docente y asistente`() {
        assertEquals(listOf(Perfil.Docente, Perfil.Asistente), viewModel.perfilesDisponibles)
    }

    @Test
    fun `formulario vacio marca todos los errores y no llama al microservicio`() = runTest {
        viewModel.onRegistrar()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertNotNull(estado.errorAlias)
        assertNotNull(estado.errorClave)
        assertNotNull(estado.errorConfirmacion)
        assertNotNull(estado.errorPalabraClave)
        assertEquals("Elige un perfil", estado.errorPerfil)
        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any(), any()) }
    }

    @Test
    fun `contrasenas distintas muestran error en la confirmacion`() = runTest {
        completar(confirmacion = "otra123")
        viewModel.onRegistrar()

        assertEquals("Las contraseñas no coinciden", viewModel.uiState.value.errorConfirmacion)
    }

    @Test
    fun `al corregir los campos se limpian los errores`() {
        viewModel.onRegistrar()
        completar()

        val estado = viewModel.uiState.value
        assertNull(estado.errorAlias)
        assertNull(estado.errorClave)
        assertNull(estado.errorConfirmacion)
        assertNull(estado.errorPalabraClave)
        assertNull(estado.errorPerfil)
    }

    @Test
    fun `registro correcto marca la cuenta como registrada`() = runTest {
        coEvery { repositorio.registrar("docente2", "clave123", Perfil.Docente, "colegio") } returns
            Usuario(id = 7, alias = "docente2", perfil = Perfil.Docente, activo = false)
        completar()

        viewModel.onRegistrar()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.registrado)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `alias repetido muestra el mensaje del servidor`() = runTest {
        coEvery { repositorio.registrar(any(), any(), any(), any()) } throws errorHttp(409)
        completar()

        viewModel.onRegistrar()
        advanceUntilIdle()

        assertEquals("Mensaje del servidor", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.registrado)
    }

    @Test
    fun `sin conexion muestra el aviso`() = runTest {
        coEvery { repositorio.registrar(any(), any(), any(), any()) } throws IOException()
        completar()

        viewModel.onRegistrar()
        advanceUntilIdle()

        assertEquals(MENSAJE_SIN_CONEXION, viewModel.uiState.value.errorGeneral)
    }
}
