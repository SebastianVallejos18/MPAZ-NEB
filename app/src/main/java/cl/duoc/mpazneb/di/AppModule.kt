package cl.duoc.mpazneb.di

import android.content.Context
import cl.duoc.mpazneb.data.local.MpazDatabase
import cl.duoc.mpazneb.data.local.almacenPreferencias
import cl.duoc.mpazneb.data.remote.RetrofitInstance
import cl.duoc.mpazneb.data.repository.ActividadRepository
import cl.duoc.mpazneb.data.repository.AsignacionRepository
import cl.duoc.mpazneb.data.repository.ColeccionRepository
import cl.duoc.mpazneb.data.repository.PokemonRepository
import cl.duoc.mpazneb.data.repository.PreferenciasRepository
import cl.duoc.mpazneb.data.repository.UsuarioRepository

// Contenedor simple de dependencias: crea una sola instancia de cada repositorio.
// Los ViewModels los reciben por constructor; en las pruebas se reemplazan por mocks de MockK.
object AppModule {

    // Contexto de la aplicación (lo entrega MpazApplication al iniciar); Room lo necesita
    private lateinit var contexto: Context

    fun iniciar(context: Context) {
        contexto = context.applicationContext
    }

    // Persistencia EXTERNA: microservicios Spring Boot + MySQL (y la PokeAPI)
    val usuarioRepository by lazy { UsuarioRepository(RetrofitInstance.usuarioApi) }
    val actividadRepository by lazy { ActividadRepository(RetrofitInstance.actividadApi) }
    val asignacionRepository by lazy { AsignacionRepository(RetrofitInstance.asignacionApi) }
    val pokemonRepository by lazy { PokemonRepository(RetrofitInstance.pokeApi) }

    // Persistencia LOCAL: DataStore (preferencia del tema)
    val preferenciasRepository by lazy { PreferenciasRepository(contexto.almacenPreferencias) }

    // Persistencia LOCAL: Room (SQLite en el teléfono)
    val coleccionRepository by lazy {
        ColeccionRepository(MpazDatabase.obtener(contexto).pokemonGanadoDao())
    }
}
