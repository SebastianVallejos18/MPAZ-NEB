package cl.duoc.mpazneb.data.repository

import cl.duoc.mpazneb.data.local.PokemonGanadoDao
import cl.duoc.mpazneb.data.local.PokemonGanadoEntity
import cl.duoc.mpazneb.data.local.aModelo
import cl.duoc.mpazneb.pikachu
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ColeccionRepositoryTest {

    // Mock del DAO de Room: no se crea una base de datos real
    private val dao = mockk<PokemonGanadoDao>()
    private val repositorio = ColeccionRepository(dao, reloj = { 5000L })

    private val fila = PokemonGanadoEntity(
        id = 1, estudianteId = 3, pokemonId = 25, nombre = "Pikachu",
        imagenUrl = "https://img/25.png", tipos = "electric", actividad = "Sumas hasta 20", fecha = 5000
    )

    @Test
    fun `guardar inserta el pokemon con el estudiante la actividad y la fecha`() = runTest {
        val esperado = fila.copy(id = 0)
        coEvery { dao.insertar(esperado) } returns 1L

        val id = repositorio.guardar(3, pikachu, "Sumas hasta 20")

        assertEquals(1L, id)
        coVerify { dao.insertar(esperado) }
    }

    @Test
    fun `observar convierte las filas al modelo`() = runTest {
        every { dao.observarDe(3) } returns flowOf(listOf(fila))

        val lista = repositorio.observar(3).first()

        assertEquals(1, lista.size)
        assertEquals("Pikachu", lista[0].nombre)
        assertEquals(listOf("electric"), lista[0].tipos)
    }

    @Test
    fun `liberar elimina la fila y contar consulta el DAO`() = runTest {
        coEvery { dao.eliminar(fila) } returns Unit
        coEvery { dao.contarDe(3) } returns 2

        repositorio.liberar(fila.aModelo())
        assertEquals(2, repositorio.contar(3))

        coVerify { dao.eliminar(fila) }
    }
}
