package cl.duoc.mpazneb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import cl.duoc.mpazneb.viewmodel.RecuperarClaveViewModel

@Composable
fun RecuperarClaveScreen(
    onVolver: () -> Unit,
    viewModel: RecuperarClaveViewModel = viewModel()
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
                titulo = "Recuperar contraseña",
                subtitulo = "Con tu alias y tu palabra clave",
                textoAccion = "Volver",
                onAccion = onVolver
            )

            CampoTexto(
                valor = estado.alias,
                onValorChange = viewModel::onAliasChange,
                etiqueta = "Alias",
                error = estado.errorAlias
            )
            CampoTexto(
                valor = estado.palabraClave,
                onValorChange = viewModel::onPalabraClaveChange,
                etiqueta = "Palabra clave de recuperación",
                error = estado.errorPalabraClave
            )
            CampoClave(
                valor = estado.nuevaClave,
                onValorChange = viewModel::onNuevaClaveChange,
                etiqueta = "Nueva contraseña",
                error = estado.errorNuevaClave,
                ayuda = "Mínimo 6 caracteres"
            )
            CampoClave(
                valor = estado.confirmacion,
                onValorChange = viewModel::onConfirmacionChange,
                etiqueta = "Repetir nueva contraseña",
                error = estado.errorConfirmacion
            )

            AvisoFormulario(mensaje = estado.errorGeneral, esError = true)
            AvisoFormulario(mensaje = estado.mensajeExito, esError = false)

            if (estado.mensajeExito == null) {
                BotonCarga(texto = "Cambiar contraseña", cargando = estado.cargando, onClick = viewModel::onRecuperar)
            } else {
                OutlinedButton(onClick = onVolver, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Ir a iniciar sesión")
                }
            }

            Text(
                text = "Si no recuerdas tu palabra clave, pide al administrador que revise tu cuenta.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
