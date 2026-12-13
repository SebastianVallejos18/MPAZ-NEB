package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.data.repository.ActividadRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.Actividad
import cl.duoc.mpazneb.model.EstadoActividad
import cl.duoc.mpazneb.util.validarEstado
import kotlinx.coroutines.flow.update

data class RevisarActividadUiState(
    val actividad: Actividad? = null,
    val cantidadPreguntas: Int = 0,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    // Mensaje al terminar el asistente ("Actividad publicada", "Guardada como borrador")
    val terminado: String? = null
) {
    val puedePublicar: Boolean get() = actividad != null && cantidadPreguntas > 0
}

// Paso 3 del asistente: revisar el resumen y decidir si la actividad queda disponible o en borrador.
// Hereda de BaseViewModel (estado + try-catch en un solo lugar).
class RevisarActividadViewModel(
    private val repositorio: ActividadRepository = AppModule.actividadRepository
) : BaseViewModel<RevisarActividadUiState>(RevisarActividadUiState()) {

    override fun estaCargando(estado: RevisarActividadUiState) = estado.cargando
    override fun conCarga(estado: RevisarActividadUiState, cargando: Boolean) = estado.copy(cargando = cargando)
    override fun conError(estado: RevisarActividadUiState, mensaje: String) = estado.copy(errorGeneral = mensaje)

    fun cargar(actividadId: Long) {
        ejecutar("No se pudo cargar la actividad") {
            val actividad = repositorio.buscarPorId(actividadId)
            val cantidad = repositorio.preguntasDe(actividadId).size
            _uiState.update {
                it.copy(
                    actividad = actividad,
                    cantidadPreguntas = cantidad,
                    errorGeneral = if (actividad == null) "La actividad ya no existe" else null
                )
            }
        }
    }

    fun publicar() = cambiarEstado(EstadoActividad.Disponible, "Actividad publicada: las asistentes ya pueden asignarla")

    fun guardarBorrador() = cambiarEstado(EstadoActividad.Borrador, "Actividad guardada como borrador")

    private fun cambiarEstado(nuevo: EstadoActividad, mensajeExito: String) {
        val estado = _uiState.value
        val actividad = estado.actividad ?: return
        // Misma regla que el formulario: no se publica sin preguntas
        val error = validarEstado(nuevo, estado.cantidadPreguntas)
        if (error != null) {
            _uiState.update { it.copy(errorGeneral = error) }
            return
        }
        ejecutar("No se pudo guardar el estado de la actividad") {
            // Si ya tenía ese estado no hace falta llamar al microservicio
            val actualizada = if (actividad.estado == nuevo) actividad
            else repositorio.actualizar(actividad.copy(estado = nuevo))
            _uiState.update { it.copy(actividad = actualizada, terminado = mensajeExito, errorGeneral = null) }
        }
    }
}
