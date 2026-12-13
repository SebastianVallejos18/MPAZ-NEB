package cl.duoc.mpazneb.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import cl.duoc.mpazneb.model.Modulo
import cl.duoc.mpazneb.model.Perfil

// Colores fijos por categoría, cada uno con versión clara y oscura.
// Módulos (los mismos que usa la escuela): Lectura = rojo, Matemática = azul.
// Perfiles: Administrador = morado, Docente = turquesa, Asistente = naranjo, Estudiante = verde.
data class ColoresCategoria(
    val principal: Color,
    val sobrePrincipal: Color,
    val contenedor: Color,
    val sobreContenedor: Color
)

private class ParColores(val claro: ColoresCategoria, val oscuro: ColoresCategoria)

private val Lectura = ParColores(
    ColoresCategoria(Color(0xFFC62828), Color.White, Color(0xFFFFDAD6), Color(0xFF410002)),
    ColoresCategoria(Color(0xFFFFB4AB), Color(0xFF690005), Color(0xFF7A1C16), Color(0xFFFFDAD6))
)
private val Matematica = ParColores(
    ColoresCategoria(Color(0xFF1565C0), Color.White, Color(0xFFD3E3FD), Color(0xFF001C38)),
    ColoresCategoria(Color(0xFFA4C8FF), Color(0xFF00315D), Color(0xFF0B3F7A), Color(0xFFD3E3FD))
)
private val Administrador = ParColores(
    ColoresCategoria(Color(0xFF6A1B9A), Color.White, Color(0xFFF3DAFF), Color(0xFF2E004B)),
    ColoresCategoria(Color(0xFFE1B6FF), Color(0xFF4A0072), Color(0xFF55246F), Color(0xFFF3DAFF))
)
private val Docente = ParColores(
    ColoresCategoria(Color(0xFF00796B), Color.White, Color(0xFFB2EBE2), Color(0xFF00201C)),
    ColoresCategoria(Color(0xFF80D5C8), Color(0xFF003731), Color(0xFF00504A), Color(0xFFB2EBE2))
)
private val Asistente = ParColores(
    ColoresCategoria(Color(0xFFB85C00), Color.White, Color(0xFFFFDCC2), Color(0xFF2E1500)),
    ColoresCategoria(Color(0xFFFFB77C), Color(0xFF4C2700), Color(0xFF6B3A00), Color(0xFFFFDCC2))
)
private val Estudiante = ParColores(
    ColoresCategoria(Color(0xFF2E7D32), Color.White, Color(0xFFC8F0C4), Color(0xFF002204)),
    ColoresCategoria(Color(0xFF9CD69A), Color(0xFF00390A), Color(0xFF1E5221), Color(0xFFC8F0C4))
)

// Elige la versión clara u oscura según el fondo del tema que se está usando
@Composable
private fun segunTema(par: ParColores): ColoresCategoria =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) par.oscuro else par.claro

@Composable
fun coloresDe(modulo: Modulo): ColoresCategoria = segunTema(
    when (modulo) {
        Modulo.Lectura -> Lectura
        Modulo.Matematica -> Matematica
    }
)

@Composable
fun coloresDe(perfil: Perfil): ColoresCategoria = segunTema(
    when (perfil) {
        Perfil.Administrador -> Administrador
        Perfil.Docente -> Docente
        Perfil.Asistente -> Asistente
        Perfil.Estudiante -> Estudiante
    }
)
