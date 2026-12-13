package cl.duoc.mpazneb.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// DataStore de preferencias: un archivo pequeño clave-valor dentro del teléfono.
// Se usa para datos simples (el tema); Room queda para datos con estructura (la colección).
val Context.almacenPreferencias: DataStore<Preferences> by preferencesDataStore(name = "preferencias")
