package cl.duoc.mpazneb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.ui.components.AvisoFormulario
import cl.duoc.mpazneb.ui.components.BotonCarga
import cl.duoc.mpazneb.ui.components.CampoClave
import cl.duoc.mpazneb.ui.components.CampoTexto
import cl.duoc.mpazneb.ui.components.EncabezadoPantalla
import cl.duoc.mpazneb.ui.components.SelectorChips
import cl.duoc.mpazneb.viewmodel.RegistroViewModel

// Formulario de registro para docentes y asistentes.
// Toda la validación vive en RegistroViewModel; aquí solo se dibuja el estado.
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EncabezadoPantalla(
                titulo = "Crear cuenta",
                subtitulo = "Para docentes y asistentes de la escuela",
                textoAccion = "Volver",
                onAccion = onVolver
            )

            Text(
                text = "Usa un alias, no tu nombre real. Tu cuenta quedará pendiente hasta que el administrador la apruebe.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CampoTexto(
                valor = estado.alias,
                onValorChange = viewModel::onAliasChange,
                etiqueta = "Alias",
                error = estado.errorAlias
            )

            SelectorChips(
                titulo = "Perfil",
                opciones = viewModel.perfilesDisponibles,
                seleccionada = estado.perfil,
                etiqueta = { it?.etiqueta ?: "" },
                onSeleccionar = { perfil -> if (perfil != null) viewModel.onPerfilChange(perfil) },
                error = estado.errorPerfil
            )
            estado.perfil?.let { perfil ->
                Text(
                    text = perfil.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            CampoClave(
                valor = estado.clave,
                onValorChange = viewModel::onClaveChange,
                etiqueta = "Contraseña",
                error = estado.errorClave,
                ayuda = "Mínimo 6 caracteres"
            )
            CampoClave(
                valor = estado.confirmacion,
                onValorChange = viewModel::onConfirmacionChange,
                etiqueta = "Repetir contraseña",
                error = estado.errorConfirmacion
            )
            CampoTexto(
                valor = estado.palabraClave,
                onValorChange = viewModel::onPalabraClaveChange,
                etiqueta = "Palabra clave de recuperación",
                error = estado.errorPalabraClave
            )
            Text(
                text = "La necesitarás si olvidas tu contraseña.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AvisoFormulario(mensaje = estado.errorGeneral, esError = true)

            BotonCarga(texto = "Crear cuenta", cargando = estado.cargando, onClick = viewModel::onRegistrar)
        }
    }

    if (estado.registrado) {
        AlertDialog(
            onDismissRequest = onVolver,
            title = { Text("Cuenta creada") },
            text = { Text("Tu cuenta quedó pendiente de aprobación. Podrás ingresar cuando el administrador la active.") },
            confirmButton = {
                TextButton(onClick = onVolver) { Text("Volver al inicio") }
            }
        )
    }
}
