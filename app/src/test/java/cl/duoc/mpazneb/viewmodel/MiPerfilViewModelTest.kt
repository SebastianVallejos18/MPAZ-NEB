package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.docente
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

class MiPerfilViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = MiPerfilViewModel(repositorio).also { it.cargar(docente) }

    @Test
    fun `cargar copia el alias del usuario y no se repite`() {
        assertEquals("docente1", viewModel.uiState.value.alias)
        viewModel.onAliasChange("otro")
        viewModel.cargar(docente)
        assertEquals("otro", viewModel.uiState.value.alias)
    }

    @Test
    fun `sin contrasena actual no se guarda`() = runTest {
        viewModel.onGuardar()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorClaveActual)
        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `nueva contrasena sin confirmar marca error`() = runTest {
        viewModel.onClaveActualChange("docente123")
        viewModel.onNuevaClaveChange("nueva123")
        viewModel.onGuardar()

        assertEquals("Repite la contraseña", viewModel.uiState.value.errorConfirmacion)
    }

    @Test
    fun `nueva contrasena o palabra clave cortas marcan error`() = runTest {
        viewModel.onClaveActualChange("docente123")
        viewModel.onNuevaClaveChange("123")
        viewModel.onPalabraClaveChange("ab")
        viewModel.onGuardar()

        assertNotNull(viewModel.uiState.value.errorNuevaClave)
        assertNotNull(viewModel.uiState.value.errorPalabraClave)
    }

    @Test
    fun `guardar correcto actualiza el usuario y limpia las claves`() = runTest {
        val renombrado = docente.copy(alias = "profe_ana")
        coEvery { repositorio.actualizarPerfil(6, "profe_ana", "docente123", "nueva123", "") } returns renombrado
        viewModel.onAliasChange("profe_ana")
        viewModel.onClaveActualChange("docente123")
        viewModel.onNuevaClaveChange("nueva123")
        viewModel.onConfirmacionChange("nueva123")

        viewModel.onGuardar()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals(renombrado, estado.usuarioActualizado)
        assertEquals("Perfil actualizado", estado.mensajeExito)
        assertEquals("", estado.claveActual)
        assertNull(estado.errorGeneral)
    }

    @Test
    fun `contrasena actual incorrecta muestra el error del servidor`() = runTest {
        coEvery { repositorio.actualizarPerfil(any(), any(), any(), any(), any()) } throws errorHttp(401)
        viewModel.onClaveActualChange("mala123")

        viewModel.onGuardar()
        advanceUntilIdle()

        assertEquals("Mensaje del servidor", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.usuarioActualizado)
    }
}
