package cl.duoc.mpazneb.model

// Pokémon que el estudiante ganó y quedó guardado en SU teléfono (Room)
data class PokemonGanado(
    val id: Long = 0,
    val estudianteId: Long,
    val pokemonId: Int,
    val nombre: String,
    val imagenUrl: String,
    val tipos: List<String>,
    val actividad: String,
    val fecha: Long
)
