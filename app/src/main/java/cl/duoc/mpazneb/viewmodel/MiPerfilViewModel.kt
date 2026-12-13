package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.util.validarAlias
import cl.duoc.mpazneb.util.validarClaveOpcional
import cl.duoc.mpazneb.util.validarConfirmacion
import cl.duoc.mpazneb.util.validarPalabraClaveOpcional
import kotlinx.coroutines.flow.update

data class MiPerfilUiState(
    val usuario: Usuario? = null,
    val alias: String = "",
    val claveActual: String = "",
    val nuevaClave: String = "",
    val confirmacion: String = "",
    val nuevaPalabraClave: String = "",
    val errorAlias: String? = null,
    val errorClaveActual: String? = null,
    val errorNuevaClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorPalabraClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val mensajeExito: String? = null,
    // Usuario devuelto por el microservicio, para actualizar la sesión
    val usuarioActualizado: Usuario? = null
)

class MiPerfilViewModel(
    private val repositorio: UsuarioRepository = AppModule.usuarioRepository
) : BaseViewModel<MiPerfilUiState>(MiPerfilUiState()) {

    override fun estaCargando(estado: MiPerfilUiState) = estado.cargando
    override fun conCarga(estado: MiPerfilUiState, cargando: Boolean) = estado.copy(cargando = cargando)
    override fun conError(estado: MiPerfilUiState, mensaje: String) = estado.copy(errorGeneral = mensaje)

    // Se llama al abrir la pantalla con el usuario de la sesión
    fun cargar(usuario: Usuario) {
        if (_uiState.value.usuario == null) {
            _uiState.update { it.copy(usuario = usuario, alias = usuario.alias) }
        }
    }

    fun onAliasChange(valor: String) = _uiState.update {
        it.copy(alias = valor, errorAlias = if (it.errorAlias != null) validarAlias(valor) else null, mensajeExito = null)
    }

    fun onClaveActualChange(valor: String) = _uiState.update {
        it.copy(claveActual = valor, errorClaveActual = null, errorGeneral = null, mensajeExito = null)
    }

    fun onNuevaClaveChange(valor: String) = _uiState.update {
        it.copy(
            nuevaClave = valor,
            errorNuevaClave = if (it.errorNuevaClave != null) validarClaveOpcional(valor) else null,
            mensajeExito = null
        )
    }

    fun onConfirmacionChange(valor: String) = _uiState.update {
        it.copy(confirmacion = valor, errorConfirmacion = null, mensajeExito = null)
    }

    fun onPalabraClaveChange(valor: String) = _uiState.update {
        it.copy(
            nuevaPalabraClave = valor,
            errorPalabraClave = if (it.errorPalabraClave != null) validarPalabraClaveOpcional(valor) else null,
            mensajeExito = null
        )
    }

    fun onGuardar() {
        val estado = _uiState.value
        val usuario = estado.usuario ?: return

        val errorAlias = validarAlias(estado.alias)
        val errorClaveActual = if (estado.claveActual.isBlank()) "Ingresa tu contraseña actual para confirmar" else null
        val errorNuevaClave = validarClaveOpcional(estado.nuevaClave)
        // La confirmación solo se pide si se escribe una nueva contraseña
        val errorConfirmacion =
            if (estado.nuevaClave.isNotEmpty()) validarConfirmacion(estado.nuevaClave, estado.confirmacion) else null
        val errorPalabraClave = validarPalabraClaveOpcional(estado.nuevaPalabraClave)

        if (errorAlias != null || errorClaveActual != null || errorNuevaClave != null ||
            errorConfirmacion != null || errorPalabraClave != null
        ) {
            _uiState.update {
                it.copy(
                    errorAlias = errorAlias,
                    errorClaveActual = errorClaveActual,
                    errorNuevaClave = errorNuevaClave,
                    errorConfirmacion = errorConfirmacion,
                    errorPalabraClave = errorPalabraClave,
                    errorGeneral = null
                )
            }
            return
        }

        ejecutar("No se pudo guardar tu perfil") {
            val actualizado = repositorio.actualizarPerfil(
                id = usuario.id,
                alias = estado.alias.trim(),
                claveActual = estado.claveActual,
                nuevaClave = estado.nuevaClave,
                nuevaPalabraClave = estado.nuevaPalabraClave.trim()
            )
            _uiState.update {
                it.copy(
                    usuario = actualizado,
                    alias = actualizado.alias,
                    claveActual = "",
                    nuevaClave = "",
                    confirmacion = "",
                    nuevaPalabraClave = "",
                    usuarioActualizado = actualizado,
                    mensajeExito = "Perfil actualizado"
                )
            }
        }
    }
}
