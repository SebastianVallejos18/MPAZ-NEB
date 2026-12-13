package cl.duoc.mpazneb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.ui.components.AvisoFormulario
import cl.duoc.mpazneb.ui.components.BotonCarga
import cl.duoc.mpazneb.ui.components.CampoClave
import cl.duoc.mpazneb.ui.components.CampoTexto
import cl.duoc.mpazneb.ui.components.EncabezadoPantalla
import cl.duoc.mpazneb.util.formatearFecha
import cl.duoc.mpazneb.viewmodel.MiPerfilViewModel

@Composable
fun MiPerfilScreen(
    usuario: Usuario?,
    onPerfilActualizado: (Usuario) -> Unit,
    onVolver: () -> Unit,
    viewModel: MiPerfilViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(usuario) {
        if (usuario != null) viewModel.cargar(usuario)
    }

    // Cuando el microservicio confirma el cambio, se actualiza la sesión
    LaunchedEffect(estado.usuarioActualizado) {
        estado.usuarioActualizado?.let { onPerfilActualizado(it) }
    }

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
                titulo = "Mi perfil",
                subtitulo = estado.usuario?.alias,
                textoAccion = "Volver",
                onAccion = onVolver
            )

            estado.usuario?.let { actual ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = actual.perfil.etiqueta,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = actual.perfil.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (actual.ultimoAcceso > 0) {
                            Text(
                                text = "Último acceso: ${formatearFecha(actual.ultimoAcceso)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            CampoTexto(
                valor = estado.alias,
                onValorChange = viewModel::onAliasChange,
                etiqueta = "Alias",
                error = estado.errorAlias
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Cambiar contraseña (opcional)", style = MaterialTheme.typography.titleSmall)
            CampoClave(
                valor = estado.nuevaClave,
                onValorChange = viewModel::onNuevaClaveChange,
                etiqueta = "Nueva contraseña",
                error = estado.errorNuevaClave,
                ayuda = "Déjala vacía para mantener la actual"
            )
            if (estado.nuevaClave.isNotEmpty()) {
                CampoClave(
                    valor = estado.confirmacion,
                    onValorChange = viewModel::onConfirmacionChange,
                    etiqueta = "Repetir nueva contraseña",
                    error = estado.errorConfirmacion
                )
            }
            CampoTexto(
                valor = estado.nuevaPalabraClave,
                onValorChange = viewModel::onPalabraClaveChange,
                etiqueta = "Nueva palabra clave (opcional)",
                error = estado.errorPalabraClave
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            CampoClave(
                valor = estado.claveActual,
                onValorChange = viewModel::onClaveActualChange,
                etiqueta = "Contraseña actual",
                error = estado.errorClaveActual,
                ayuda = "Obligatoria para guardar cambios"
            )

            AvisoFormulario(mensaje = estado.errorGeneral, esError = true)
            AvisoFormulario(mensaje = estado.mensajeExito, esError = false)

            BotonCarga(texto = "Guardar cambios", cargando = estado.cargando, onClick = viewModel::onGuardar)
        }
    }
}
