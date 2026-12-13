package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.data.repository.UsuarioRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.util.validarAlias
import kotlinx.coroutines.flow.update

data class GestionUsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val filtroPerfil: Perfil? = null,
    val soloPendientes: Boolean = false,
    val nuevoAlias: String = "",
    val errorNuevoAlias: String? = null,
    val errorGeneral: String? = null,
    val mensaje: String? = null,
    val cargando: Boolean = false,
    val cargado: Boolean = false
) {
    // Lista que se muestra según los filtros elegidos
    val usuariosVisibles: List<Usuario>
        get() = usuarios.filter { usuario ->
            val pasaPerfil = filtroPerfil == null || usuario.perfil == filtroPerfil
            val pasaPendiente = !soloPendientes || !usuario.activo
            pasaPerfil && pasaPendiente
        }

    val cantidadPendientes: Int
        get() = usuarios.count { !it.activo }
}

// Pantalla del Administrador: aprueba registros, activa/desactiva cuentas,
// crea estudiantes y elimina cuentas (CRUD completo sobre ms-usuarios)
class GestionUsuariosViewModel(
    private val repositorio: UsuarioRepository = AppModule.usuarioRepository
) : BaseViewModel<GestionUsuariosUiState>(GestionUsuariosUiState()) {

    override fun estaCargando(estado: GestionUsuariosUiState) = estado.cargando
    override fun conCarga(estado: GestionUsuariosUiState, cargando: Boolean) = estado.copy(cargando = cargando)
    override fun conError(estado: GestionUsuariosUiState, mensaje: String) = estado.copy(errorGeneral = mensaje)

    fun cargar() {
        _uiState.update { it.copy(errorGeneral = null) }
        ejecutar("No se pudieron cargar los usuarios") {
            val usuarios = repositorio.listarTodos()
            _uiState.update { it.copy(usuarios = usuarios, cargado = true) }
        }
    }

    fun onFiltroPerfil(perfil: Perfil?) = _uiState.update { it.copy(filtroPerfil = perfil) }

    fun onSoloPendientes(valor: Boolean) = _uiState.update { it.copy(soloPendientes = valor) }

    // Aprobar una cuenta pendiente o desactivar una activa
    fun cambiarEstado(usuario: Usuario) {
        val nuevoEstado = !usuario.activo
        ejecutar("No se pudo cambiar el estado de la cuenta") {
            val actualizado = repositorio.cambiarEstado(usuario.id, nuevoEstado)
            _uiState.update {
                it.copy(
                    usuarios = it.usuarios.map { u -> if (u.id == actualizado.id) actualizado else u },
                    mensaje = if (nuevoEstado) "Cuenta de ${usuario.alias} aprobada" else "Cuenta de ${usuario.alias} desactivada",
                    errorGeneral = null
                )
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        ejecutar("No se pudo eliminar la cuenta") {
            repositorio.eliminar(usuario.id)
            _uiState.update {
                it.copy(
                    usuarios = it.usuarios.filter { u -> u.id != usuario.id },
                    mensaje = "Cuenta de ${usuario.alias} eliminada",
                    errorGeneral = null
                )
            }
        }
    }

    fun onNuevoAliasChange(valor: String) = _uiState.update {
        it.copy(
            nuevoAlias = valor,
            errorNuevoAlias = if (it.errorNuevoAlias != null) validarAlias(valor) else null
        )
    }

    fun crearEstudiante() {
        val alias = _uiState.value.nuevoAlias.trim()
        val error = validarAlias(alias)
        if (error != null) {
            _uiState.update { it.copy(errorNuevoAlias = error) }
            return
        }
        ejecutar("No se pudo crear el estudiante") {
            val nuevo = repositorio.crearEstudiante(alias)
            _uiState.update {
                it.copy(
                    usuarios = it.usuarios + nuevo,
                    nuevoAlias = "",
                    mensaje = "Estudiante $alias creado",
                    errorGeneral = null
                )
            }
        }
    }

    fun limpiarMensaje() = _uiState.update { it.copy(mensaje = null) }
}
