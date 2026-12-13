package cl.duoc.mpazneb.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import cl.duoc.mpazneb.model.TemaApp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class PreferenciasRepositoryTest {

    // Mock del DataStore: no se crea un archivo real
    private val almacen = mockk<DataStore<Preferences>>()
    private val repositorio by lazy { PreferenciasRepository(almacen) }

    @Test
    fun `lee el tema guardado`() = runTest {
        every { almacen.data } returns flowOf(preferencesOf(PreferenciasRepository.CLAVE_TEMA to "OSCURO"))
        assertEquals(TemaApp.Oscuro, repositorio.tema.first())
    }

    @Test
    fun `sin nada guardado usa el tema del sistema`() = runTest {
        every { almacen.data } returns flowOf(emptyPreferences())
        assertEquals(TemaApp.Sistema, repositorio.tema.first())
    }

    @Test
    fun `si el archivo no se puede leer usa el tema del sistema`() = runTest {
        every { almacen.data } returns flow { throw IOException("archivo dañado") }
        assertEquals(TemaApp.Sistema, repositorio.tema.first())
    }

    @Test
    fun `guardar escribe en el DataStore`() = runTest {
        every { almacen.data } returns flowOf(emptyPreferences())
        coEvery { almacen.updateData(any()) } returns preferencesOf(PreferenciasRepository.CLAVE_TEMA to "CLARO")

        repositorio.guardarTema(TemaApp.Claro)

        coVerify { almacen.updateData(any()) }
    }
}
