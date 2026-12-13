package cl.duoc.mpazneb.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazneb.R
import cl.duoc.mpazneb.model.Usuario
import cl.duoc.mpazneb.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onIngresoEstudiante: () -> Unit,
    onRegistro: () -> Unit,
    onRecuperarClave: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    // Cuando el ViewModel informa un usuario ingresado, se avisa a quien llamó la pantalla
    LaunchedEffect(estado.usuarioIngresado) {
        estado.usuarioIngresado?.let { onLoginExitoso(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo propio (res/drawable/logo_mpaz.xml), con una pequeña animación de entrada
        var logoVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { logoVisible = true }
        val escalaLogo by animateFloatAsState(
            targetValue = if (logoVisible) 1f else 0.6f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "escalaLogo"
        )
        Image(
            painter = painterResource(R.drawable.logo_mpaz),
            contentDescription = "Logo MPAZ NEB",
            modifier = Modifier
                .size(120.dp)
                .scale(escalaLogo)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "MPAZ NEB",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Nivelación en Lectura y Matemática",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = estado.alias,
            onValueChange = viewModel::onAliasChange,
            label = { Text("Alias") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            trailingIcon = {
                if (estado.errorAlias != null) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = "Error en el alias",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            isError = estado.errorAlias != null,
            supportingText = { estado.errorAlias?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                errorTextColor = MaterialTheme.colorScheme.error
            )
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = estado.clave,
            onValueChange = viewModel::onClaveChange,
            label = { Text("Contraseña") },
            leadingIcon = { Icon(imageVector = Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                if (estado.errorClave != null) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = "Error en la contraseña",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            isError = estado.errorClave != null,
            supportingText = { estado.errorClave?.let { Text(it) } },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                errorTextColor = MaterialTheme.colorScheme.error
            )
        )

        AnimatedVisibility(visible = estado.errorGeneral != null) {
            Text(
                text = estado.errorGeneral ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = viewModel::onIngresar,
            enabled = !estado.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Ingresar", style = MaterialTheme.typography.titleMedium)
            }
        }

        TextButton(onClick = onRecuperarClave, modifier = Modifier.fillMaxWidth()) {
            Text("¿Olvidaste tu contraseña?")
        }

        TextButton(onClick = onRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("¿Eres docente o asistente? Crear cuenta")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = onIngresoEstudiante,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Soy estudiante: ingresar con código")
        }
    }
}