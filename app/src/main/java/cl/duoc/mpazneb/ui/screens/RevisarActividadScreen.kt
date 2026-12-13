package cl.duoc.mpazneb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.ui.components.AvisoFormulario
import cl.duoc.mpazneb.ui.components.BotonCarga
import cl.duoc.mpazneb.ui.components.EncabezadoPantalla
import cl.duoc.mpazneb.ui.components.IndicadorPasos
import cl.duoc.mpazneb.util.etiquetaCurso
import cl.duoc.mpazneb.util.etiquetaDificultad
import cl.duoc.mpazneb.util.etiquetaEstado
import cl.duoc.mpazneb.ui.components.ChipModulo
import cl.duoc.mpazneb.ui.theme.coloresDe
import cl.duoc.mpazneb.viewmodel.RevisarActividadViewModel

// Paso 3 del asistente de actividades: resumen + publicar o dejar en borrador
@Composable
fun RevisarActividadScreen(
    actividadId: Long,
    onAnterior: () -> Unit,
    onSalir: () -> Unit,
    onTerminar: () -> Unit,
    viewModel: RevisarActividadViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(actividadId) { viewModel.cargar(actividadId) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EncabezadoPantalla(
                titulo = "Revisar y publicar",
                subtitulo = estado.actividad?.nombre,
                textoAccion = "Salir",
                onAccion = onSalir
            )
            IndicadorPasos(pasoActual = 3)

            estado.actividad?.let { actividad ->
                val colores = coloresDe(actividad.modulo)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colores.contenedor, contentColor = colores.sobreContenedor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ChipModulo(actividad.modulo)
                        Text(actividad.nombre, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${etiquetaCurso(actividad.cursoRecomendado)} · " +
                                etiquetaDificultad(actividad.dificultad),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("Contenido: ${actividad.contenido}", style = MaterialTheme.typography.bodyMedium)
                        Text("Intentos permitidos: ${actividad.intentosPermitidos}", style = MaterialTheme.typography.bodyMedium)
                        Text("Estado actual: ${etiquetaEstado(actividad.estado)}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Text("Antes de publicar", style = MaterialTheme.typography.titleMedium)
                FilaRevision(icono = Icons.Filled.CheckCircle, correcto = true, texto = "Datos de la actividad completos")
                FilaRevision(
                    icono = if (estado.cantidadPreguntas > 0) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    correcto = estado.cantidadPreguntas > 0,
                    texto = if (estado.cantidadPreguntas > 0) "${estado.cantidadPreguntas} pregunta(s) creada(s)"
                    else "Falta al menos una pregunta"
                )
            }

            AvisoFormulario(mensaje = estado.errorGeneral, esError = true)

            Spacer(Modifier.height(8.dp))
            BotonCarga(
                texto = "Publicar para las asistentes",
                cargando = estado.cargando,
                onClick = viewModel::publicar
            )
            OutlinedButton(
                onClick = viewModel::guardarBorrador,
                enabled = !estado.cargando && estado.actividad != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Guardar como borrador")
            }
            TextButton(onClick = onAnterior, modifier = Modifier.fillMaxWidth()) {
                Text("← Volver a las preguntas")
            }
        }
    }

    estado.terminado?.let { mensaje ->
        AlertDialog(
            onDismissRequest = onTerminar,
            title = { Text("¡Listo!") },
            text = { Text(mensaje) },
            confirmButton = { TextButton(onClick = onTerminar) { Text("Ir al catálogo") } }
        )
    }
}

@Composable
private fun FilaRevision(icono: ImageVector, correcto: Boolean, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icono,
            contentDescription = null,
            tint = if (correcto) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.bodyLarge)
    }
}
