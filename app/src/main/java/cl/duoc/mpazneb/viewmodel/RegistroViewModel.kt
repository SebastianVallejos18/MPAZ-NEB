package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.util.validarAlias
import cl.duoc.mpazneb.util.validarClave
import cl.duoc.mpazneb.util.validarConfirmacion
import cl.duoc.mpazneb.util.validarPalabraClave
import cl.duoc.mpazneb.util.validarPerfilRegistro
import kotlinx.coroutines.flow.update

data class RegistroUiState(
    val alias: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val palabraClave: String = "",
    val perfil: Perfil? = null,
    val errorAlias: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorPalabraClave: String? = null,
    val errorPerfil: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val registrado: Boolean = false
)

class RegistroViewModel(
    private val repositorio: UsuarioRepository = AppModule.usuarioRepository
) : BaseViewModel<RegistroUiState>(RegistroUiState()) {

    // Solo los perfiles que pueden registrarse desde la app (Docente y Asistente)
    val perfilesDisponibles: List<Perfil> = Perfil.todos().filter { it.seRegistraDesdeApp }

    override fun estaCargando(estado: RegistroUiState) = estado.cargando
    override fun conCarga(estado: RegistroUiState, cargando: Boolean) = estado.copy(cargando = cargando)
    override fun conError(estado: RegistroUiState, mensaje: String) = estado.copy(errorGeneral = mensaje)

    fun onAliasChange(valor: String) = _uiState.update {
        it.copy(alias = valor, errorAlias = if (it.errorAlias != null) validarAlias(valor) else null, errorGeneral = null)
    }

    fun onClaveChange(valor: String) = _uiState.update {
        it.copy(clave = valor, errorClave = if (it.errorClave != null) validarClave(valor) else null, errorGeneral = null)
    }

    fun onConfirmacionChange(valor: String) = _uiState.update {
        it.copy(
            confirmacion = valor,
            errorConfirmacion = if (it.errorConfirmacion != null) validarConfirmacion(it.clave, valor) else null,
            errorGeneral = null
        )
    }

    fun onPalabraClaveChange(valor: String) = _uiState.update {
        it.copy(
            palabraClave = valor,
            errorPalabraClave = if (it.errorPalabraClave != null) validarPalabraClave(valor) else null,
            errorGeneral = null
        )
    }

    fun onPerfilChange(perfil: Perfil) = _uiState.update {
        it.copy(perfil = perfil, errorPerfil = null, errorGeneral = null)
    }

    fun onRegistrar() {
        val estado = _uiState.value
        val errorAlias = validarAlias(estado.alias)
        val errorClave = validarClave(estado.clave)
        val errorConfirmacion = validarConfirmacion(estado.clave, estado.confirmacion)
        val errorPalabraClave = validarPalabraClave(estado.palabraClave)
        val errorPerfil = validarPerfilRegistro(estado.perfil)

        val hayErrores = errorAlias != null || errorClave != null || errorConfirmacion != null ||
                errorPalabraClave != null || errorPerfil != null
        if (hayErrores) {
            _uiState.update {
                it.copy(
                    errorAlias = errorAlias,
                    errorClave = errorClave,
                    errorConfirmacion = errorConfirmacion,
                    errorPalabraClave = errorPalabraClave,
                    errorPerfil = errorPerfil,
                    errorGeneral = null
                )
            }
            return
        }

        val perfil = estado.perfil ?: return
        ejecutar("No se pudo crear la cuenta. Intenta nuevamente") {
            repositorio.registrar(estado.alias.trim(), estado.clave, perfil, estado.palabraClave.trim())
            _uiState.update { it.copy(registrado = true) }
        }
    }
}
