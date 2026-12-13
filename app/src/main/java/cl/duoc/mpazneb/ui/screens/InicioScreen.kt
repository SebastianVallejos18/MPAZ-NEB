package cl.duoc.mpazneb.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.mpazneb.R
import cl.duoc.mpazneb.ui.components.SelectorTema
import cl.duoc.mpazneb.ui.components.TarjetaAcceso

// Pantalla de bienvenida: el usuario elige cómo entra.
// Izquierda: personal de la escuela (login, crear cuenta, recuperar contraseña).
// Derecha: estudiante (código de la asignación).
@Composable
fun InicioScreen(
    onPersonal: () -> Unit,
    onEstudiante: () -> Unit
) {
    // Logo con rebote al abrir la app
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val escalaLogo by animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escalaLogo"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_mpaz),
            contentDescription = "Logo MPAZ NEB",
            modifier = Modifier
                .size(120.dp)
                .scale(escalaLogo)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "MPAZ NEB",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Nivelación en Lectura y Matemática",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Text(
            text = "¿Cómo quieres ingresar?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        // Las dos tarjetas lado a lado y con la misma altura
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaAcceso(
                icono = Icons.Filled.AccountCircle,
                titulo = "Personal",
                descripcion = "Docentes, asistentes y administración",
                textoAccion = "Iniciar sesión",
                colorFondo = MaterialTheme.colorScheme.primaryContainer,
                colorTexto = MaterialTheme.colorScheme.onPrimaryContainer,
                colorIcono = MaterialTheme.colorScheme.primary,
                onClick = onPersonal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            TarjetaAcceso(
                icono = Icons.Filled.Face,
                titulo = "Estudiante",
                descripcion = "Ingresa con el código que te da la asistente",
                textoAccion = "Tengo un código",
                colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                colorTexto = MaterialTheme.colorScheme.onSecondaryContainer,
                colorIcono = MaterialTheme.colorScheme.secondary,
                onClick = onEstudiante,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Uso supervisado en la Escuela Escritora Marcela Paz",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        SelectorTema()
    }
}
