package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.util.validarAlias
import cl.duoc.mpazneb.util.validarClave
import cl.duoc.mpazneb.util.validarConfirmacion
import cl.duoc.mpazneb.util.validarPalabraClave
import kotlinx.coroutines.flow.update

data class RecuperarClaveUiState(
    val alias: String = "",
    val palabraClave: String = "",
    val nuevaClave: String = "",
    val confirmacion: String = "",
    val errorAlias: String? = null,
    val errorPalabraClave: String? = null,
    val errorNuevaClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val mensajeExito: String? = null
)

// Recuperación sin correo: el caso no permite correo institucional,
// así que se usa la palabra clave que el usuario eligió al registrarse
class RecuperarClaveViewModel(
    private val repositorio: UsuarioRepository = AppModule.usuarioRepository
) : BaseViewModel<RecuperarClaveUiState>(RecuperarClaveUiState()) {

    override fun estaCargando(estado: RecuperarClaveUiState) = estado.cargando
    override fun conCarga(estado: RecuperarClaveUiState, cargando: Boolean) = estado.copy(cargando = cargando)
    override fun conError(estado: RecuperarClaveUiState, mensaje: String) = estado.copy(errorGeneral = mensaje)

    fun onAliasChange(valor: String) = _uiState.update {
        it.copy(alias = valor, errorAlias = if (it.errorAlias != null) validarAlias(valor) else null, errorGeneral = null)
    }

    fun onPalabraClaveChange(valor: String) = _uiState.update {
        it.copy(
            palabraClave = valor,
            errorPalabraClave = if (it.errorPalabraClave != null) validarPalabraClave(valor) else null,
            errorGeneral = null
        )
    }

    fun onNuevaClaveChange(valor: String) = _uiState.update {
        it.copy(
            nuevaClave = valor,
            errorNuevaClave = if (it.errorNuevaClave != null) validarClave(valor) else null,
            errorGeneral = null
        )
    }

    fun onConfirmacionChange(valor: String) = _uiState.update {
        it.copy(
            confirmacion = valor,
            errorConfirmacion = if (it.errorConfirmacion != null) validarConfirmacion(it.nuevaClave, valor) else null,
            errorGeneral = null
        )
    }

    fun onRecuperar() {
        val estado = _uiState.value
        val errorAlias = validarAlias(estado.alias)
        val errorPalabraClave = validarPalabraClave(estado.palabraClave)
        val errorNuevaClave = validarClave(estado.nuevaClave)
        val errorConfirmacion = validarConfirmacion(estado.nuevaClave, estado.confirmacion)

        if (errorAlias != null || errorPalabraClave != null || errorNuevaClave != null || errorConfirmacion != null) {
            _uiState.update {
                it.copy(
                    errorAlias = errorAlias,
                    errorPalabraClave = errorPalabraClave,
                    errorNuevaClave = errorNuevaClave,
                    errorConfirmacion = errorConfirmacion,
                    errorGeneral = null
                )
            }
            return
        }

        ejecutar("No se pudo cambiar la contraseña") {
            val mensaje = repositorio.recuperarClave(estado.alias.trim(), estado.palabraClave.trim(), estado.nuevaClave)
            _uiState.update {
                it.copy(
                    mensajeExito = mensaje.ifBlank { "Contraseña actualizada" },
                    nuevaClave = "",
                    confirmacion = ""
                )
            }
        }
    }
}
