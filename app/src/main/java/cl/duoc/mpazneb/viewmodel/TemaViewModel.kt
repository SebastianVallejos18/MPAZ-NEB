package cl.duoc.mpazneb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazneb.data.repository.PreferenciasRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.TemaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Lee y guarda el tema (claro / oscuro / sistema) en DataStore
class TemaViewModel(
    private val repositorio: PreferenciasRepository = AppModule.preferenciasRepository
) : ViewModel() {

    // Mientras se lee el archivo se usa el tema del sistema
    val tema: StateFlow<TemaApp> = repositorio.tema
        .stateIn(viewModelScope, SharingStarted.Eagerly, TemaApp.Sistema)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cambiarTema(nuevo: TemaApp) {
        viewModelScope.launch {
            try {
                repositorio.guardarTema(nuevo)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "No se pudo guardar el tema"
            }
        }
    }
}
