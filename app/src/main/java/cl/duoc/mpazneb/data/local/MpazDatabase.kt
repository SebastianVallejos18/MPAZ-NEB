package cl.duoc.mpazneb.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Base de datos LOCAL de la app. Solo guarda la colección de Pokémon del estudiante:
// es un dato personal y cosmético del dispositivo, no lo necesitan la docente ni la asistente.
// Lo pedagógico (actividades, asignaciones, resultados) vive en los microservicios + MySQL.
@Database(entities = [PokemonGanadoEntity::class], version = 1, exportSchema = false)
abstract class MpazDatabase : RoomDatabase() {

    abstract fun pokemonGanadoDao(): PokemonGanadoDao

    companion object {
        @Volatile
        private var instancia: MpazDatabase? = null

        // Una sola instancia para toda la app
        fun obtener(context: Context): MpazDatabase {
            val existente = instancia
            if (existente != null) return existente
            synchronized(this) {
                val nueva = Room.databaseBuilder(
                    context.applicationContext,
                    MpazDatabase::class.java,
                    "mpaz_local.db"
                ).build()
                instancia = nueva
                return nueva
            }
        }
    }
}
