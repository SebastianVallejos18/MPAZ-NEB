package cl.duoc.mpazneb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazneb.data.repository.ActividadRepository
import cl.duoc.mpazneb.data.repository.AsignacionRepository
import cl.duoc.mpazneb.data.repository.ColeccionRepository
import cl.duoc.mpazneb.data.repository.PokemonRepository
import cl.duoc.mpazneb.di.AppModule
import cl.duoc.mpazneb.model.Asignacion
import cl.duoc.mpazneb.model.EstadoAsignacion
import cl.duoc.mpazneb.model.Modulo
import cl.duoc.mpazneb.model.Pokemon
import cl.duoc.mpazneb.model.Pregunta
import cl.duoc.mpazneb.model.Respuesta
import cl.duoc.mpazneb.util.LectorVoz
import cl.duoc.mpazneb.util.Vibrador
import cl.duoc.mpazneb.util.mensajeDeError
import cl.duoc.mpazneb.util.mereceRecompensa
import cl.duoc.mpazneb.util.permiteLecturaEnVoz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class EtapaSesion {
    data object Instrucciones : EtapaSesion()
    data object Respondiendo : EtapaSesion()
    data object Retroalimentacion : EtapaSesion()
    data object Resultado : EtapaSesion()
}

data class SesionEstudianteUiState(
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val nombreActividad: String = "",
    // Módulo de la actividad (rojo Lectura / azul Matemática en la pantalla)
    val modulo: Modulo? = null,
    val instrucciones: String = "",
    val textoBase: String = "",
    val preguntas: List<Pregunta> = emptyList(),
    val etapa: EtapaSesion = EtapaSesion.Instrucciones,
    val indice: Int = 0,
    val opcionElegida: Int? = null,
    val confirmando: Boolean = false,
    val esCorrecta: Boolean = false,
    val aciertos: Int = 0,
    val errores: Int = 0,
    val intento: Int = 1,
    val intentosPermitidos: Int = 1,
    val vozActiva: Boolean = false,
    val mensaje: String? = null,
    // Premio de la PokeAPI al terminar con al menos un acierto
    val premio: Pokemon? = null,
    val cargandoPremio: Boolean = false,
    // true cuando el premio quedó guardado en la colección local (Room)
    val premioGuardado: Boolean = false
) {
    val preguntaActual: Pregunta? get() = preguntas.getOrNull(indice)
    val puedeReintentar: Boolean get() = intento < intentosPermitidos
}

// AndroidViewModel porque el lector de voz y el vibrador necesitan el contexto de la app.
// @JvmOverloads crea el constructor (Application) que usa viewModel(); en las pruebas se pasan mocks.
class SesionEstudianteViewModel @JvmOverloads constructor(
    application: Application,
    private val actividadRepo: ActividadRepository = AppModule.actividadRepository,
    private val asignacionRepo: AsignacionRepository = AppModule.asignacionRepository,
    private val pokemonRepo: PokemonRepository = AppModule.pokemonRepository,
    private val lector: LectorVoz = LectorVoz(application),
    private val vibrador: Vibrador = Vibrador(application),
    private val coleccionRepo: ColeccionRepository = AppModule.coleccionRepository
) : AndroidViewModel(application) {

    val hablando: StateFlow<Boolean> = lector.hablando
    val vozDisponible: StateFlow<Boolean> = lector.disponible

    private val _uiState = MutableStateFlow(SesionEstudianteUiState())
    val uiState: StateFlow<SesionEstudianteUiState> = _uiState.asStateFlow()

    private var asignacion: Asignacion? = null
    private var cargado = false

    fun cargar(asignacionId: Long) {
        if (cargado) return
        cargado = true

        viewModelScope.launch {
            try {
                val encontrada = asignacionRepo.buscarPorId(asignacionId)
                val actividad = encontrada?.let { actividadRepo.buscarPorId(it.actividadId) }
                if (encontrada == null || actividad == null) {
                    _uiState.update { it.copy(cargando = false, mensaje = "No se pudo abrir la actividad") }
                    return@launch
                }

                val preguntas = actividadRepo.preguntasDe(actividad.id)
                if (preguntas.isEmpty()) {
                    _uiState.update {
                        it.copy(cargando = false, mensaje = "Esta actividad todavía no tiene preguntas")
                    }
                    return@launch
                }

                var actual: Asignacion = encontrada
                var etapa: EtapaSesion = EtapaSesion.Instrucciones
                var indice = 0

                when (encontrada.estado) {
                    EstadoAsignacion.Pendiente -> {
                        // Primera vez que entra: se inicia el intento 1 en el microservicio
                        actual = asignacionRepo.actualizarProgreso(
                            encontrada.copy(
                                estado = EstadoAsignacion.EnDesarrollo,
                                intentos = 1,
                                aciertos = 0,
                                errores = 0
                            )
                        )
                    }
                    EstadoAsignacion.EnDesarrollo -> {
                        // Retoma donde quedó: tantas preguntas respondidas como respuestas del intento
                        indice = asignacionRepo.respuestasDe(encontrada.id, encontrada.intentos).size
                        etapa = if (indice >= preguntas.size) EtapaSesion.Resultado else EtapaSesion.Respondiendo
                    }
                    EstadoAsignacion.Finalizada -> {
                        indice = preguntas.size
                        etapa = EtapaSesion.Resultado
                    }
                }

                asignacion = actual

                val vozActiva = permiteLecturaEnVoz(actividad.cursoRecomendado, actividad.lecturaEnVoz)
                if (vozActiva) lector.preparar()
                _uiState.update {
                    it.copy(
                        cargando = false,
                        nombreActividad = actividad.nombre,
                        modulo = actividad.modulo,
                        instrucciones = actividad.instrucciones,
                        textoBase = actividad.textoBase,
                        preguntas = preguntas,
                        etapa = etapa,
                        indice = indice,
                        aciertos = actual.aciertos,
                        errores = actual.errores,
                        intento = actual.intentos,
                        intentosPermitidos = actividad.intentosPermitidos,
                        vozActiva = vozActiva
                    )
                }

                if (etapa == EtapaSesion.Resultado) {
                    cargarPremio()
                    // Si quedó en el resultado del último intento sin cerrarse, se cierra ahora
                    if (actual.intentos >= actividad.intentosPermitidos) finalizar()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensaje = mensajeDeError(e, "No se pudo abrir la actividad"))
                }
            }
        }
    }

    fun comenzar() {
        lector.detener()
        _uiState.update { it.copy(etapa = EtapaSesion.Respondiendo) }
    }

    fun elegirOpcion(indice: Int) {
        _uiState.update { it.copy(opcionElegida = indice, mensaje = null) }
    }

    fun pedirEnviar() {
        if (_uiState.value.opcionElegida == null) {
            _uiState.update { it.copy(mensaje = "Elige una respuesta antes de enviar") }
        } else {
            _uiState.update { it.copy(confirmando = true, mensaje = null) }
        }
    }

    fun cancelarEnvio() {
        lector.detener()
        _uiState.update { it.copy(confirmando = false) }
    }

    fun confirmarEnvio() {
        lector.detener()
        val e = _uiState.value
        val pregunta = e.preguntaActual ?: return
        val elegida = e.opcionElegida ?: return
        val actual = asignacion ?: return
        if (e.guardando) return

        val acerto = elegida == pregunta.respuestaCorrecta

        _uiState.update { it.copy(confirmando = false, guardando = true) }

        viewModelScope.launch {
            try {
                // El microservicio guarda la respuesta y suma el acierto/error en una transacción,
                // y devuelve la asignación ya actualizada
                val actualizada = asignacionRepo.registrarRespuesta(
                    Respuesta(
                        asignacionId = actual.id,
                        preguntaId = pregunta.id,
                        intento = e.intento,
                        opcionElegida = elegida,
                        esCorrecta = acerto
                    )
                )
                asignacion = actualizada
                if (acerto) vibrador.acierto() else vibrador.refuerzo()
                _uiState.update {
                    it.copy(
                        etapa = EtapaSesion.Retroalimentacion,
                        esCorrecta = acerto,
                        aciertos = actualizada.aciertos,
                        errores = actualizada.errores
                    )
                }
            } catch (ex: Exception) {
                _uiState.update {
                    it.copy(mensaje = mensajeDeError(ex, "No se pudo guardar tu respuesta. Intenta de nuevo"))
                }
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }

    fun siguiente() {
        lector.detener()
        val e = _uiState.value
        if (e.indice + 1 < e.preguntas.size) {
            _uiState.update {
                it.copy(indice = it.indice + 1, opcionElegida = null, etapa = EtapaSesion.Respondiendo)
            }
        } else {
            _uiState.update { it.copy(indice = it.preguntas.size, etapa = EtapaSesion.Resultado) }
            cargarPremio()
            // Si no quedan intentos, la asignación se cierra y el código deja de servir
            if (!e.puedeReintentar) {
                viewModelScope.launch { finalizar() }
            }
        }
    }

    fun reintentar() {
        lector.detener()
        val actual = asignacion ?: return
        if (!_uiState.value.puedeReintentar) return

        viewModelScope.launch {
            try {
                val nueva = asignacionRepo.actualizarProgreso(
                    actual.copy(intentos = actual.intentos + 1, aciertos = 0, errores = 0)
                )
                asignacion = nueva
                _uiState.update {
                    it.copy(
                        intento = nueva.intentos,
                        indice = 0,
                        opcionElegida = null,
                        aciertos = 0,
                        errores = 0,
                        premio = null,
                        premioGuardado = false,
                        etapa = EtapaSesion.Respondiendo
                    )
                }
            } catch (ex: Exception) {
                _uiState.update {
                    it.copy(mensaje = mensajeDeError(ex, "No se pudo iniciar otro intento. Intenta de nuevo"))
                }
            }
        }
    }

    // El estudiante decide terminar aunque le queden intentos
    fun terminar(alTerminar: () -> Unit) {
        viewModelScope.launch {
            finalizar()
            alTerminar()
        }
    }

    private suspend fun finalizar() {
        val actual = asignacion ?: return
        if (actual.estado == EstadoAsignacion.Finalizada) return
        try {
            asignacion = asignacionRepo.actualizarProgreso(actual.copy(estado = EstadoAsignacion.Finalizada))
        } catch (ex: Exception) {
            _uiState.update { it.copy(mensaje = mensajeDeError(ex, "No se pudo cerrar la actividad")) }
        }
    }

    // si el estudiante tuvo al menos un acierto, se muestra un Pokémon como premio.
    // Si la PokeAPI falla, la sesión sigue normal: el premio es un extra, no bloquea nada.
    private fun cargarPremio() {
        val e = _uiState.value
        if (!mereceRecompensa(e.aciertos) || e.premio != null || e.cargandoPremio) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargandoPremio = true) }
            try {
                val pokemon = pokemonRepo.obtenerPremio()
                _uiState.update { it.copy(premio = pokemon) }
                guardarEnColeccion(pokemon)
            } catch (ex: Exception) {
                _uiState.update { it.copy(premio = null) }
            } finally {
                _uiState.update { it.copy(cargandoPremio = false) }
            }
        }
    }

    // Persistencia local: el premio se guarda en Room para verlo después en "Mi colección".
    // Si falla, solo no queda guardado; la sesión sigue igual.
    private suspend fun guardarEnColeccion(pokemon: Pokemon) {
        val estudianteId = asignacion?.estudianteId ?: return
        try {
            coleccionRepo.guardar(estudianteId, pokemon, _uiState.value.nombreActividad)
            _uiState.update { it.copy(premioGuardado = true) }
        } catch (ex: Exception) {
            _uiState.update { it.copy(premioGuardado = false) }
        }
    }

    fun alternarLectura(texto: String) {
        if (hablando.value) lector.detener() else lector.leer(texto)
    }

    override fun onCleared() {
        lector.liberar()
        vibrador.cancelar()
        super.onCleared()
    }
}
