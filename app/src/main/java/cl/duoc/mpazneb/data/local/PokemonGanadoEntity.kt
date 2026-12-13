package cl.duoc.mpazneb.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla local "coleccion_pokemon" (SQLite dentro del teléfono, gestionada por Room).
// Los tipos se guardan como texto separado por comas: "grass,poison"
@Entity(tableName = "coleccion_pokemon")
data class PokemonGanadoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val estudianteId: Long,
    val pokemonId: Int,
    val nombre: String,
    val imagenUrl: String,
    val tipos: String,
    val actividad: String,
    val fecha: Long
)
