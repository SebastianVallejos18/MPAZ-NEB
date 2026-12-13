package cl.duoc.mpazneb.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.model.TemaApp
import cl.duoc.mpazneb.viewmodel.TemaViewModel

// Botones segmentados: Sistema | Claro | Oscuro. La elección queda guardada en DataStore.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorTema(
    modifier: Modifier = Modifier,
    viewModel: TemaViewModel = viewModel()
) {
    val temaActual by viewModel.tema.collectAsState()
    val error by viewModel.error.collectAsState()
    val opciones = TemaApp.todos()

    Column(modifier = modifier.fillMaxWidth()) {
        Text("Tema de la app", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            opciones.forEachIndexed { indice, tema ->
                SegmentedButton(
                    selected = tema == temaActual,
                    onClick = { viewModel.cambiarTema(tema) },
                    shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size),
                    label = { Text(tema.etiqueta) }
                )
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
