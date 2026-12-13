package cl.duoc.mpazneb.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Título de pantalla con subtítulo y botón de acción a la derecha (Volver, Salir, etc.)
@Composable
fun EncabezadoPantalla(
    titulo: String,
    subtitulo: String?,
    textoAccion: String,
    onAccion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = titulo, style = MaterialTheme.typography.headlineSmall)
            if (subtitulo != null) {
                Text(text = subtitulo, style = MaterialTheme.typography.bodyMedium)
            }
        }
        TextButton(onClick = onAccion) {
            Text(textoAccion)
        }
    }
}
