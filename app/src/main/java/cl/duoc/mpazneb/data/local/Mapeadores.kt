package cl.duoc.mpazneb.data.local

import cl.duoc.mpazneb.model.PokemonGanado

// Conversión entre la fila de Room y el modelo de la app
fun PokemonGanadoEntity.aModelo(): PokemonGanado = PokemonGanado(
    id = id,
    estudianteId = estudianteId,
    pokemonId = pokemonId,
    nombre = nombre,
    imagenUrl = imagenUrl,
    tipos = if (tipos.isBlank()) emptyList() else tipos.split(","),
    actividad = actividad,
    fecha = fecha
)

fun PokemonGanado.aEntidad(): PokemonGanadoEntity = PokemonGanadoEntity(
    id = id,
    estudianteId = estudianteId,
    pokemonId = pokemonId,
    nombre = nombre,
    imagenUrl = imagenUrl,
    tipos = tipos.joinToString(","),
    actividad = actividad,
    fecha = fecha
)
