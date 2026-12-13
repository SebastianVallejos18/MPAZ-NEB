package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RecuperarClaveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = RecuperarClaveViewModel(repositorio)

    private fun completar() {
        viewModel.onAliasChange("admin")
        viewModel.onPalabraClaveChange("marcelapaz")
        viewModel.onNuevaClaveChange("nueva123")
        viewModel.onConfirmacionChange("nueva123")
    }

    @Test
    fun `campos invalidos no llaman al microservicio`() = runTest {
        viewModel.onRecuperar()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertNotNull(estado.errorAlias)
        assertNotNull(estado.errorPalabraClave)
        assertNotNull(estado.errorNuevaClave)
        assertNotNull(estado.errorConfirmacion)
        coVerify(exactly = 0) { repositorio.recuperarClave(any(), any(), any()) }
    }

    @Test
    fun `al corregir se revalidan los campos`() {
        viewModel.onRecuperar()
        completar()

        val estado = viewModel.uiState.value
        assertNull(estado.errorAlias)
        assertNull(estado.errorPalabraClave)
        assertNull(estado.errorNuevaClave)
        assertNull(estado.errorConfirmacion)
    }

    @Test
    fun `recuperacion correcta muestra el mensaje y limpia las claves`() = runTest {
        coEvery { repositorio.recuperarClave("admin", "marcelapaz", "nueva123") } returns "Contraseña actualizada"
        completar()

        viewModel.onRecuperar()
        advanceUntilIdle()

        assertEquals("Contraseña actualizada", viewModel.uiState.value.mensajeExito)
        assertEquals("", viewModel.uiState.value.nuevaClave)
    }

    @Test
    fun `palabra clave incorrecta muestra el error del servidor`() = runTest {
        coEvery { repositorio.recuperarClave(any(), any(), any()) } throws errorHttp(401)
        completar()

        viewModel.onRecuperar()
        advanceUntilIdle()

        assertEquals("Mensaje del servidor", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.mensajeExito)
    }
}
