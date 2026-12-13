package cl.duoc.mpazneb.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import cl.duoc.mpazneb.model.TemaApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Repositorio LOCAL de preferencias (DataStore). Guarda el tema elegido.
class PreferenciasRepository(private val almacen: DataStore<Preferences>) {

    // Flow: cuando cambia el tema guardado, toda la app se vuelve a pintar
    val tema: Flow<TemaApp> = almacen.data
        .catch { error ->
            // Si el archivo no se puede leer se usa el tema del sistema
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferencias -> TemaApp.desde(preferencias[CLAVE_TEMA]) }

    suspend fun guardarTema(tema: TemaApp) {
        almacen.edit { preferencias -> preferencias[CLAVE_TEMA] = tema.clave }
    }

    companion object {
        val CLAVE_TEMA = stringPreferencesKey("tema")
    }
}
