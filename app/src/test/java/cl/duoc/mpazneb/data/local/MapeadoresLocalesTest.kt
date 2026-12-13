package cl.duoc.mpazneb.data.local

import cl.duoc.mpazneb.model.PokemonGanado
import org.junit.Assert.assertEquals
import org.junit.Test

class MapeadoresLocalesTest {

    @Test
    fun `los tipos se guardan como texto y vuelven como lista`() {
        val modelo = PokemonGanado(
            id = 4, estudianteId = 3, pokemonId = 1, nombre = "Bulbasaur",
            imagenUrl = "https://img/1.png", tipos = listOf("grass", "poison"),
            actividad = "Sumas hasta 20", fecha = 1000
        )

        val entidad = modelo.aEntidad()

        assertEquals("grass,poison", entidad.tipos)
        assertEquals(modelo, entidad.aModelo())
    }

    @Test
    fun `tipos vacios vuelven como lista vacia`() {
        val entidad = PokemonGanadoEntity(
            estudianteId = 3, pokemonId = 1, nombre = "x", imagenUrl = "", tipos = "",
            actividad = "", fecha = 0
        )
        assertEquals(emptyList<String>(), entidad.aModelo().tipos)
    }
}
