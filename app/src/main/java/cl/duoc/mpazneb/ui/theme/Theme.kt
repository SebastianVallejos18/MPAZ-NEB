package cl.duoc.mpazneb.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = AzulMpaz,
    onPrimary = Color.White,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = AzulTextoContenedor,
    secondary = DoradoLogro,
    onSecondary = Color.White,
    secondaryContainer = DoradoContenedor,
    onSecondaryContainer = DoradoTextoContenedor,
    tertiary = VerdeMatematica,
    onTertiary = Color.White,
    tertiaryContainer = VerdeContenedor,
    onTertiaryContainer = VerdeTextoContenedor,
    background = FondoClaro,
    onBackground = TextoClaro,
    surface = FondoClaro,
    onSurface = TextoClaro,
    surfaceVariant = SuperficieVarianteClaro,
    onSurfaceVariant = TextoVarianteClaro
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulOscuro,
    onPrimary = AzulSobreOscuro,
    primaryContainer = AzulContenedorOscuro,
    onPrimaryContainer = AzulContenedor,
    secondary = DoradoOscuro,
    onSecondary = DoradoSobreOscuro,
    secondaryContainer = DoradoContenedorOscuro,
    onSecondaryContainer = DoradoContenedor,
    tertiary = VerdeOscuro,
    onTertiary = VerdeSobreOscuro,
    tertiaryContainer = VerdeContenedorOscuro,
    onTertiaryContainer = VerdeContenedor,
    background = FondoOscuro,
    onBackground = TextoOscuro,
    surface = FondoOscuro,
    onSurface = TextoOscuro,
    surfaceVariant = SuperficieVarianteOscuro,
    onSurfaceVariant = TextoVarianteOscuro
)

// Se usan siempre los colores propios de MPAZ NEB.
// (Se quitó el "color dinámico" de Android 12+, que reemplazaba la paleta por los colores del fondo de pantalla)
@Composable
fun MPAZNEBTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
