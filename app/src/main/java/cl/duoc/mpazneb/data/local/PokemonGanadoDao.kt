package cl.duoc.mpazneb.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO: las operaciones que Room convierte en SQL al compilar (KSP)
@Dao
interface PokemonGanadoDao {

    @Insert
    suspend fun insertar(pokemon: PokemonGanadoEntity): Long

    // Flow: la pantalla se actualiza sola cuando la tabla cambia
    @Query("SELECT * FROM coleccion_pokemon WHERE estudianteId = :estudianteId ORDER BY fecha DESC")
    fun observarDe(estudianteId: Long): Flow<List<PokemonGanadoEntity>>

    @Query("SELECT COUNT(*) FROM coleccion_pokemon WHERE estudianteId = :estudianteId")
    suspend fun contarDe(estudianteId: Long): Int

    @Delete
    suspend fun eliminar(pokemon: PokemonGanadoEntity)
}
