package cl.duoc.mpazneb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazneb.data.repository.ColeccionRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.PokemonGanado
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ColeccionUiState(
    val cargando: Boolean = true,
    val pokemones: List<PokemonGanado> = emptyList(),
    val porLiberar: PokemonGanado? = null,
    val mensaje: String? = null
) {
    val vacia: Boolean get() = !cargando && pokemones.isEmpty()
}

// "Mi colección": lee y borra en Room (sin internet ni microservicios)
class ColeccionViewModel(
    private val repositorio: ColeccionRepository = AppModule.coleccionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ColeccionUiState())
    val uiState: StateFlow<ColeccionUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    fun cargar(estudianteId: Long) {
        if (observacion != null) return
        // Cada vez que la tabla cambia (insertar/eliminar), el Flow entrega la lista nueva
        observacion = viewModelScope.launch {
            try {
                repositorio.observar(estudianteId).collect { lista ->
                    _uiState.update { it.copy(cargando = false, pokemones = lista) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, mensaje = "No se pudo leer tu colección") }
            }
        }
    }

    fun pedirLiberar(pokemon: PokemonGanado) = _uiState.update { it.copy(porLiberar = pokemon) }

    fun cancelarLiberar() = _uiState.update { it.copy(porLiberar = null) }

    fun confirmarLiberar() {
        val pokemon = _uiState.value.porLiberar ?: return
        _uiState.update { it.copy(porLiberar = null) }
        viewModelScope.launch {
            try {
                repositorio.liberar(pokemon)
                _uiState.update { it.copy(mensaje = "${pokemon.nombre} volvió a la naturaleza") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = "No se pudo liberar a ${pokemon.nombre}") }
            }
        }
    }

    fun limpiarMensaje() = _uiState.update { it.copy(mensaje = null) }
}
