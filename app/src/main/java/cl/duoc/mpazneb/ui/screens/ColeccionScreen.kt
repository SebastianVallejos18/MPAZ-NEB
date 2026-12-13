package cl.duoc.mpazneb.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.model.PokemonGanado
import cl.duoc.mpazneb.ui.components.EncabezadoPantalla
import cl.duoc.mpazneb.util.etiquetaTipoPokemon
import cl.duoc.mpazneb.util.formatearFecha
import cl.duoc.mpazneb.viewmodel.ColeccionViewModel
import coil.compose.AsyncImage

// "Mi colección": los Pokémon ganados guardados en Room (base local del teléfono)
@Composable
fun ColeccionScreen(
    estudianteId: Long,
    onVolver: () -> Unit,
    viewModel: ColeccionViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estudianteId) { viewModel.cargar(estudianteId) }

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
                EncabezadoPantalla(
                    titulo = "Mi colección",
                    subtitulo = "${estado.pokemones.size} compañeros ganados",
                    textoAccion = "Volver",
                    onAccion = onVolver
                )
            }

            if (estado.cargando) {
                item { CircularProgressIndicator() }
            }

            if (estado.vacia) {
                item {
                    Text(
                        "Todavía no tienes compañeros. ¡Responde bien una actividad para ganar uno!",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            items(estado.pokemones, key = { it.id }) { pokemon ->
                TarjetaColeccion(pokemon = pokemon, onLiberar = { viewModel.pedirLiberar(pokemon) })
            }
        }
    }

    estado.porLiberar?.let { pokemon ->
        AlertDialog(
            onDismissRequest = viewModel::cancelarLiberar,
            title = { Text("Liberar a ${pokemon.nombre}") },
            text = { Text("Se borrará de tu colección. ¿Quieres liberarlo?") },
            confirmButton = { TextButton(onClick = viewModel::confirmarLiberar) { Text("Liberar") } },
            dismissButton = { TextButton(onClick = viewModel::cancelarLiberar) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaColeccion(pokemon: PokemonGanado, onLiberar: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = pokemon.imagenUrl,
                contentDescription = "Imagen de ${pokemon.nombre}",
                modifier = Modifier.size(88.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("#${pokemon.pokemonId} ${pokemon.nombre}", style = MaterialTheme.typography.titleMedium)
                Text(
                    pokemon.tipos.joinToString(" / ") { etiquetaTipoPokemon(it) },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Ganado en: ${pokemon.actividad}", style = MaterialTheme.typography.bodySmall)
                Text(formatearFecha(pokemon.fecha), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = onLiberar, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Liberar")
                }
            }
        }
    }
}
