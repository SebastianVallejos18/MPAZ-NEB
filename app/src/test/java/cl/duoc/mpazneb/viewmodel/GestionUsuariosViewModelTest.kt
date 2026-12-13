package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.admin
import cl.duoc.mpazneb.asistente
import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.docente
import cl.duoc.mpazneb.estudiante
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.util.MENSAJE_SIN_CONEXION
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class GestionUsuariosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = GestionUsuariosViewModel(repositorio)

    private val pendiente = Usuario(id = 7, alias = "docente2", perfil = Perfil.Docente, activo = false)

    private fun TestScope.cargarLista() {
        coEvery { repositorio.listarTodos() } returns listOf(admin, docente, asistente, estudiante, pendiente)
        viewModel.cargar()
        advanceUntilIdle()
    }

    @Test
    fun `cargar trae todos los usuarios y cuenta los pendientes`() = runTest {
        cargarLista()

        val estado = viewModel.uiState.value
        assertEquals(5, estado.usuariosVisibles.size)
        assertEquals(1, estado.cantidadPendientes)
        assertTrue(estado.cargado)
    }

    @Test
    fun `filtros por perfil y solo pendientes`() = runTest {
        cargarLista()

        viewModel.onFiltroPerfil(Perfil.Docente)
        assertEquals(listOf(docente, pendiente), viewModel.uiState.value.usuariosVisibles)

        viewModel.onSoloPendientes(true)
        assertEquals(listOf(pendiente), viewModel.uiState.value.usuariosVisibles)

        viewModel.onFiltroPerfil(null)
        viewModel.onSoloPendientes(false)
        assertEquals(5, viewModel.uiState.value.usuariosVisibles.size)
    }

    @Test
    fun `aprobar una cuenta pendiente la deja activa`() = runTest {
        cargarLista()
        coEvery { repositorio.cambiarEstado(7, true) } returns pendiente.copy(activo = true)

        viewModel.cambiarEstado(pendiente)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals(0, estado.cantidadPendientes)
        assertEquals("Cuenta de docente2 aprobada", estado.mensaje)

        viewModel.limpiarMensaje()
        assertNull(viewModel.uiState.value.mensaje)
    }

    @Test
    fun `desactivar una cuenta activa`() = runTest {
        cargarLista()
        coEvery { repositorio.cambiarEstado(2, false) } returns asistente.copy(activo = false)

        viewModel.cambiarEstado(asistente)
        advanceUntilIdle()

        assertEquals("Cuenta de asistente1 desactivada", viewModel.uiState.value.mensaje)
        assertEquals(2, viewModel.uiState.value.cantidadPendientes)
    }

    @Test
    fun `eliminar quita la cuenta de la lista`() = runTest {
        cargarLista()
        coEvery { repositorio.eliminar(7) } returns Unit

        viewModel.eliminar(pendiente)
        advanceUntilIdle()

        assertEquals(4, viewModel.uiState.value.usuarios.size)
        coVerify { repositorio.eliminar(7) }
    }

    @Test
    fun `crear estudiante valida el alias antes de llamar al microservicio`() = runTest {
        viewModel.onNuevoAliasChange("a")
        viewModel.crearEstudiante()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorNuevoAlias)
        coVerify(exactly = 0) { repositorio.crearEstudiante(any()) }

        viewModel.onNuevoAliasChange("estudiante4")
        assertNull(viewModel.uiState.value.errorNuevoAlias)
    }

    @Test
    fun `crear estudiante lo agrega a la lista y limpia el campo`() = runTest {
        cargarLista()
        val nuevo = Usuario(id = 8, alias = "estudiante4", perfil = Perfil.Estudiante)
        coEvery { repositorio.crearEstudiante("estudiante4") } returns nuevo
        viewModel.onNuevoAliasChange("estudiante4")

        viewModel.crearEstudiante()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.usuarios.contains(nuevo))
        assertEquals("", viewModel.uiState.value.nuevoAlias)
    }

    @Test
    fun `sin conexion muestra el aviso`() = runTest {
        coEvery { repositorio.listarTodos() } throws IOException()

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(MENSAJE_SIN_CONEXION, viewModel.uiState.value.errorGeneral)
    }
}
