package cl.duoc.mpazneb.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mpazneb.model.Modulo
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.ui.theme.ColoresCategoria
import cl.duoc.mpazneb.ui.theme.coloresDe
import cl.duoc.mpazneb.util.etiquetaModulo

// Etiqueta redondeada de color (base para módulos y perfiles)
@Composable
fun ChipCategoria(texto: String, colores: ColoresCategoria, modifier: Modifier = Modifier) {
    Surface(
        color = colores.principal,
        contentColor = colores.sobrePrincipal,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// Roja para Lectura, azul para Matemática
@Composable
fun ChipModulo(modulo: Modulo, modifier: Modifier = Modifier) =
    ChipCategoria(etiquetaModulo(modulo), coloresDe(modulo), modifier)

// Un color por rol: Administrador, Docente, Asistente y Estudiante
@Composable
fun ChipPerfil(perfil: Perfil, modifier: Modifier = Modifier) =
    ChipCategoria(perfil.etiqueta, coloresDe(perfil), modifier)
