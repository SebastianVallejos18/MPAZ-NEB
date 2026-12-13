package cl.duoc.mpazneb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazneb.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// POO - Herencia: clase base abstracta para los ViewModels de cuentas (registro, recuperar,
// mi perfil y gestión de usuarios). Tiene el estado y el manejo de errores en un solo lugar.
// POO - Polimorfismo: cada hija sobrescribe cómo marcar "cargando" y cómo guardar el error
// en SU propio estado, y la base llama a esas funciones sin saber qué hija es.
abstract class BaseViewModel<E>(estadoInicial: E) : ViewModel() {

    protected val _uiState = MutableStateFlow(estadoInicial)
    val uiState: StateFlow<E> = _uiState.asStateFlow()

    protected abstract fun estaCargando(estado: E): Boolean
    protected abstract fun conCarga(estado: E, cargando: Boolean): E
    protected abstract fun conError(estado: E, mensaje: String): E

    // Ejecuta una llamada al microservicio: evita dobles clics, muestra el cargando
    // y convierte cualquier excepción (try-catch) en un mensaje para la pantalla
    protected fun ejecutar(porDefecto: String = "Ocurrió un error. Intenta nuevamente", operacion: suspend () -> Unit) {
        viewModelScope.launch {
            if (estaCargando(_uiState.value)) return@launch
            _uiState.update { conCarga(it, true) }
            try {
                operacion()
            } catch (e: Exception) {
                _uiState.update { conError(it, mensajeDeError(e, porDefecto)) }
            } finally {
                _uiState.update { conCarga(it, false) }
            }
        }
    }
}
