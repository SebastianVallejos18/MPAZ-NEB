package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.actividadDePrueba
import cl.duoc.mpazneb.data.repository.ActividadRepository
import cl.duoc.mpazneb.errorHttp
import cl.duoc.mpazneb.model.EstadoActividad
import cl.duoc.mpazneb.preguntaDePrueba
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RevisarActividadViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<ActividadRepository>()
    private val viewModel = RevisarActividadViewModel(repositorio)

    private val borrador = actividadDePrueba(estado = EstadoActividad.Borrador)

    private fun TestScope.cargarCon(preguntas: Int) {
        coEvery { repositorio.buscarPorId(10) } returns borrador
        coEvery { repositorio.preguntasDe(10) } returns List(preguntas) { preguntaDePrueba(id = 100L + it) }
        viewModel.cargar(10)
        advanceUntilIdle()
    }

    @Test
    fun `cargar trae la actividad y cuenta sus preguntas`() = runTest {
        cargarCon(preguntas = 3)

        val estado = viewModel.uiState.value
        assertEquals(borrador, estado.actividad)
        assertEquals(3, estado.cantidadPreguntas)
        assertTrue(estado.puedePublicar)
    }

    @Test
    fun `actividad inexistente muestra un mensaje`() = runTest {
        coEvery { repositorio.buscarPorId(99) } returns null
        coEvery { repositorio.preguntasDe(99) } returns emptyList()

        viewModel.cargar(99)
        advanceUntilIdle()

        assertEquals("La actividad ya no existe", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.puedePublicar)
    }

    @Test
    fun `publicar sin preguntas muestra el error y no llama al microservicio`() = runTest {
        cargarCon(preguntas = 0)

        viewModel.publicar()
        advanceUntilIdle()

        assertEquals("Agrega al menos una pregunta antes de dejarla disponible", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.terminado)
        coVerify(exactly = 0) { repositorio.actualizar(any()) }
    }

    @Test
    fun `publicar cambia el estado a disponible`() = runTest {
        cargarCon(preguntas = 2)
        val publicada = borrador.copy(estado = EstadoActividad.Disponible)
        coEvery { repositorio.actualizar(publicada) } returns publicada

        viewModel.publicar()
        advanceUntilIdle()

        assertEquals(EstadoActividad.Disponible, viewModel.uiState.value.actividad?.estado)
        assertEquals("Actividad publicada: las asistentes ya pueden asignarla", viewModel.uiState.value.terminado)
    }

    @Test
    fun `guardar como borrador sin cambios no llama al microservicio`() = runTest {
        cargarCon(preguntas = 0)

        viewModel.guardarBorrador()
        advanceUntilIdle()

        assertEquals("Actividad guardada como borrador", viewModel.uiState.value.terminado)
        coVerify(exactly = 0) { repositorio.actualizar(any()) }
    }

    @Test
    fun `error del servidor al publicar se muestra en pantalla`() = runTest {
        cargarCon(preguntas = 1)
        coEvery { repositorio.actualizar(any()) } throws errorHttp(409)

        viewModel.publicar()
        advanceUntilIdle()

        assertEquals("Mensaje del servidor", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.terminado)
    }

    @Test
    fun `sin actividad cargada publicar no hace nada`() = runTest {
        viewModel.publicar()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.terminado)
        assertNull(viewModel.uiState.value.errorGeneral)
    }
}
