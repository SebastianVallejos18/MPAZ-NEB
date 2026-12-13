package cl.duoc.mpazneb.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.model.Perfil
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.ui.components.CampoTexto
import cl.duoc.mpazneb.ui.components.ChipPerfil
import cl.duoc.mpazneb.ui.theme.coloresDe
import cl.duoc.mpazneb.ui.components.EncabezadoPantalla
import cl.duoc.mpazneb.ui.components.FilaFiltro
import cl.duoc.mpazneb.ui.components.MensajeError
import cl.duoc.mpazneb.util.formatearFecha
import cl.duoc.mpazneb.viewmodel.GestionUsuariosViewModel

// Inicio del Administrador: aprobar registros, activar/desactivar, crear estudiantes y eliminar
@Composable
fun GestionUsuariosScreen(
    usuario: Usuario?,
    onMiPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: GestionUsuariosViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EncabezadoPantalla(
                        titulo = "Gestión de usuarios",
                        subtitulo = "Sesión de ${usuario?.alias ?: ""}",
                        textoAccion = "Salir",
                        onAccion = onCerrarSesion
                    )
                    OutlinedButton(onClick = onMiPerfil, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Person, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Mi perfil")
                    }
                }
            }

            // Crear estudiante (alias ficticio, sin contraseña)
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Nuevo estudiante", style = MaterialTheme.typography.titleMedium)
                        CampoTexto(
                            valor = estado.nuevoAlias,
                            onValorChange = viewModel::onNuevoAliasChange,
                            etiqueta = "Alias del estudiante (ej: estudiante4)",
                            error = estado.errorNuevoAlias
                        )
                        Button(onClick = viewModel::crearEstudiante, enabled = !estado.cargando) {
                            Text("Crear estudiante")
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilaFiltro(
                        titulo = "Perfil",
                        opciones = Perfil.todos(),
                        seleccionada = estado.filtroPerfil,
                        etiqueta = { it.etiqueta },
                        onSeleccionar = viewModel::onFiltroPerfil
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = estado.soloPendientes, onCheckedChange = viewModel::onSoloPendientes)
                        Spacer(Modifier.width(8.dp))
                        Text("Solo pendientes / inactivas (${estado.cantidadPendientes})")
                    }
                    if (estado.cargando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            val error = estado.errorGeneral
            if (error != null) {
                item { MensajeError(mensaje = error, onReintentar = viewModel::cargar) }
            }

            if (estado.cargado && estado.usuariosVisibles.isEmpty()) {
                item {
                    Text(
                        "No hay usuarios con estos filtros",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(estado.usuariosVisibles, key = { it.id }) { fila ->
                TarjetaUsuario(
                    usuario = fila,
                    esUnoMismo = fila.id == usuario?.id,
                    habilitado = !estado.cargando,
                    onCambiarEstado = { viewModel.cambiarEstado(fila) },
                    onEliminar = { porEliminar = fila }
                )
            }
        }
    }

    porEliminar?.let { candidato ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar cuenta") },
            text = { Text("¿Eliminar la cuenta de ${candidato.alias}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(candidato)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esUnoMismo: Boolean,
    habilitado: Boolean,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    // Cada rol tiene su color. Animación: al desactivar la tarjeta pasa suavemente a gris,
    // y al aprobar vuelve al color del rol.
    val colores = coloresDe(usuario.perfil)
    val fondo by animateColorAsState(
        targetValue = if (usuario.activo) colores.contenedor
        else MaterialTheme.colorScheme.surfaceVariant,
        label = "fondoUsuario"
    )
    // Polimorfismo: el perfil decide qué se puede hacer con la cuenta
    val esAdministrador = usuario.perfil == Perfil.Administrador

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = fondo,
            contentColor = if (usuario.activo) colores.sobreContenedor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ChipPerfil(usuario.perfil)
                    Text(usuario.alias, style = MaterialTheme.typography.titleMedium)
                    Text(usuario.perfil.descripcion, style = MaterialTheme.typography.bodySmall)
                }
                if (!esAdministrador && !esUnoMismo) {
                    IconButton(onClick = onEliminar, enabled = habilitado) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${usuario.alias}")
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = {},
                    label = { Text(if (usuario.activo) "Activa" else "Pendiente / inactiva") }
                )
                Spacer(Modifier.weight(1f))
                if (!esAdministrador) {
                    TextButton(onClick = onCambiarEstado, enabled = habilitado) {
                        Text(if (usuario.activo) "Desactivar" else "Aprobar")
                    }
                }
            }
            if (usuario.ultimoAcceso > 0) {
                Text(
                    "Último acceso: ${formatearFecha(usuario.ultimoAcceso)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
