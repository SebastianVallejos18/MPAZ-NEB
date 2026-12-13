package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.data.repository.ColeccionRepository
import cl.duoc.mpazneb.model.PokemonGanado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ColeccionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = mockk<ColeccionRepository>()
    private val viewModel = ColeccionViewModel(repositorio)

    private val bulbasaur = PokemonGanado(
        id = 1, estudianteId = 3, pokemonId = 1, nombre = "Bulbasaur", imagenUrl = "",
        tipos = listOf("grass"), actividad = "Sumas hasta 20", fecha = 1000
    )

    // Simula la tabla de Room: cuando cambia, el Flow emite la lista nueva
    private val tabla = MutableStateFlow(listOf(bulbasaur))

    @Test
    fun `cargar muestra la coleccion del estudiante`() = runTest {
        every { repositorio.observar(3) } returns tabla

        viewModel.cargar(3)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.cargando)
        assertEquals(listOf(bulbasaur), viewModel.uiState.value.pokemones)
        assertFalse(viewModel.uiState.value.vacia)
    }

    @Test
    fun `coleccion vacia`() = runTest {
        every { repositorio.observar(3) } returns MutableStateFlow(emptyList())

        viewModel.cargar(3)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.vacia)
    }

    @Test
    fun `liberar pide confirmacion borra y la lista se actualiza sola`() = runTest {
        every { repositorio.observar(3) } returns tabla
        coEvery { repositorio.liberar(bulbasaur) } answers { tabla.value = emptyList() }
        viewModel.cargar(3)
        advanceUntilIdle()

        viewModel.pedirLiberar(bulbasaur)
        assertEquals(bulbasaur, viewModel.uiState.value.porLiberar)

        viewModel.confirmarLiberar()
        advanceUntilIdle()

        coVerify { repositorio.liberar(bulbasaur) }
        assertTrue(viewModel.uiState.value.pokemones.isEmpty())
        assertEquals("Bulbasaur volvió a la naturaleza", viewModel.uiState.value.mensaje)

        viewModel.limpiarMensaje()
        assertNull(viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cancelar no borra nada`() = runTest {
        viewModel.pedirLiberar(bulbasaur)
        viewModel.cancelarLiberar()
        viewModel.confirmarLiberar()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.porLiberar)
        coVerify(exactly = 0) { repositorio.liberar(any()) }
    }

    @Test
    fun `si falla la lectura muestra un mensaje`() = runTest {
        every { repositorio.observar(3) } returns flow { throw IllegalStateException("error") }

        viewModel.cargar(3)
        advanceUntilIdle()

        assertEquals("No se pudo leer tu colección", viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `si falla liberar muestra un mensaje`() = runTest {
        coEvery { repositorio.liberar(bulbasaur) } throws IllegalStateException("error")
        viewModel.pedirLiberar(bulbasaur)

        viewModel.confirmarLiberar()
        advanceUntilIdle()

        assertEquals("No se pudo liberar a Bulbasaur", viewModel.uiState.value.mensaje)
    }
}
