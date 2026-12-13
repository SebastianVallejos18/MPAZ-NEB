package cl.duoc.mpazneb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.model.TemaApp
import cl.duoc.mpazneb.ui.navigation.AppNavigation
import cl.duoc.mpazneb.ui.theme.MPAZNEBTheme
import cl.duoc.mpazneb.viewmodel.TemaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Tema guardado en DataStore (Sistema, Claro u Oscuro)
            val temaViewModel: TemaViewModel = viewModel()
            val tema by temaViewModel.tema.collectAsState()
            val oscuro = when (tema) {
                TemaApp.Claro -> false
                TemaApp.Oscuro -> true
                TemaApp.Sistema -> isSystemInDarkTheme()
            }

            MPAZNEBTheme(darkTheme = oscuro) {
                // Surface pinta el fondo del tema también detrás de las barras del sistema
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // safeDrawingPadding deja el contenido fuera de la barra de estado, de los
                    // botones de navegación del teléfono y del teclado (así el teclado no tapa los campos)
                    Box(modifier = Modifier.safeDrawingPadding()) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}
