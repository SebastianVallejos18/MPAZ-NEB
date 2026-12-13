package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.MainDispatcherRule
import cl.duoc.mpazneb.data.repository.PreferenciasRepository
import cl.duoc.mpazneb.model.TemaApp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class TemaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Simula el archivo de DataStore: cuando se guarda, el Flow emite el tema nuevo
    private val guardado = MutableStateFlow<TemaApp>(TemaApp.Sistema)
    private val repositorio = mockk<PreferenciasRepository>().also {
        every { it.tema } returns guardado
    }

    @Test
    fun `parte con el tema del sistema`() = runTest {
        val viewModel = TemaViewModel(repositorio)
        advanceUntilIdle()
        assertEquals(TemaApp.Sistema, viewModel.tema.value)
    }

    @Test
    fun `cambiar el tema lo guarda y la app recibe el nuevo valor`() = runTest {
        coEvery { repositorio.guardarTema(any()) } answers { guardado.value = firstArg() }
        val viewModel = TemaViewModel(repositorio)

        viewModel.cambiarTema(TemaApp.Oscuro)
        advanceUntilIdle()

        assertEquals(TemaApp.Oscuro, viewModel.tema.value)
        assertNull(viewModel.error.value)
        coVerify { repositorio.guardarTema(TemaApp.Oscuro) }
    }

    @Test
    fun `si no se puede guardar muestra un mensaje`() = runTest {
        coEvery { repositorio.guardarTema(any()) } throws IOException()
        val viewModel = TemaViewModel(repositorio)

        viewModel.cambiarTema(TemaApp.Claro)
        advanceUntilIdle()

        assertEquals("No se pudo guardar el tema", viewModel.error.value)
        assertEquals(TemaApp.Sistema, viewModel.tema.value)
    }
}
