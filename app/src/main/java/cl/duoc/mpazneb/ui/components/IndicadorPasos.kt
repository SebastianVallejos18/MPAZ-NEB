package cl.duoc.mpazneb.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Indicador del asistente de actividades: "1 Datos · 2 Preguntas · 3 Publicar".
// Los pasos terminados muestran un check y la barra avanza con animación.
@Composable
fun IndicadorPasos(
    pasoActual: Int,
    modifier: Modifier = Modifier,
    titulos: List<String> = listOf("Datos", "Preguntas", "Publicar")
) {
    val progreso by animateFloatAsState(
        targetValue = pasoActual.toFloat() / titulos.size,
        label = "progresoPasos"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            titulos.forEachIndexed { indice, titulo ->
                val numero = indice + 1
                val terminado = numero < pasoActual
                val activo = numero == pasoActual
                val colorCirculo by animateColorAsState(
                    targetValue = if (terminado || activo) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    label = "colorPaso$numero"
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorCirculo)
                    ) {
                        if (terminado) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Paso $numero terminado",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = numero.toString(),
                                color = if (activo) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                        color = if (activo) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
