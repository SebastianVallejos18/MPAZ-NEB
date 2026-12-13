package cl.duoc.mpazneb.data.repository

import cl.duoc.mpazneb.data.local.PokemonGanadoDao
import cl.duoc.mpazneb.data.local.aEntidad
import cl.duoc.mpazneb.data.local.aModelo
import cl.duoc.mpazneb.model.Pokemon
import cl.duoc.mpazneb.model.PokemonGanado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Repositorio LOCAL (Room). Mismo patrón que los repositorios remotos:
// el ViewModel no sabe si el dato viene de SQLite o de un microservicio.
class ColeccionRepository(
    private val dao: PokemonGanadoDao,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) {

    fun observar(estudianteId: Long): Flow<List<PokemonGanado>> =
        dao.observarDe(estudianteId).map { lista -> lista.map { it.aModelo() } }

    suspend fun contar(estudianteId: Long): Int = dao.contarDe(estudianteId)

    // Guarda el premio recién ganado y devuelve el id local
    suspend fun guardar(estudianteId: Long, pokemon: Pokemon, actividad: String): Long =
        dao.insertar(
            PokemonGanado(
                estudianteId = estudianteId,
                pokemonId = pokemon.id,
                nombre = pokemon.nombre,
                imagenUrl = pokemon.imagenUrl,
                tipos = pokemon.tipos,
                actividad = actividad,
                fecha = reloj()
            ).aEntidad()
        )

    // "Liberar" un Pokémon = borrarlo de la colección local
    suspend fun liberar(pokemon: PokemonGanado) = dao.eliminar(pokemon.aEntidad())
}
