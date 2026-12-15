package com.evaluacion.proyecto_vitarios_m.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evaluacion.proyecto_vitarios_m.R
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.UserViewModel

private enum class AuthMode { LOGIN, REGISTER }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    userViewModel: UserViewModel = viewModel()
) {
    val authState by userViewModel.authUiState.collectAsState()

    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var aliasInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var mostrarAyudaClave by remember { mutableStateOf(false) }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = NavyPrincipal,
        unfocusedTextColor = NavyPrincipal,
        errorTextColor = NavyPrincipal,
        focusedBorderColor = AzulDigital,
        unfocusedBorderColor = GrisAzulado,
        errorBorderColor = MaterialTheme.colorScheme.error,
        cursorColor = AzulDigital,
        errorCursorColor = AzulDigital
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(id = R.drawable.vitairos_m_logo),
            contentDescription = "Logo VITAIROS-M",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(230.dp)
                .height(62.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = FondoSecundario),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Iniciar Sesión"
                        AuthMode.REGISTER -> "Crear Cuenta"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrincipal
                )
                Text(
                    text = if (mode == AuthMode.LOGIN) {
                        "Ingresa con el correo y la contraseña de tu cuenta."
                    } else {
                        "Tu cuenta se guardará como usuario paciente."
                    },
                    fontSize = 12.sp,
                    color = GrisAzulado
                )

                Spacer(modifier = Modifier.height(12.dp))

                // El nombre se solicita solo al crear una cuenta.
                AnimatedVisibility(visible = mode == AuthMode.REGISTER) {
                    Column {
                        OutlinedTextField(
                            value = aliasInput,
                            onValueChange = { aliasInput = it },
                            label = { Text("Nombre o Alias *", fontSize = 13.sp) },
                            isError = authState.aliasError != null,
                            supportingText = {
                                authState.aliasError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }
                            },
                            trailingIcon = {
                                if (authState.aliasError != null) Text("⚠️", fontSize = 14.sp)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = inputColors
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // El correo identifica la cuenta en el inicio de sesión.
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Correo electrónico *", fontSize = 13.sp) },
                    isError = authState.emailError != null,
                    supportingText = {
                        authState.emailError?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    trailingIcon = {
                        if (authState.emailError != null) Text("⚠️", fontSize = 14.sp)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = inputColors
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Campo Contraseña (o Nueva Contraseña en recuperación)
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = {
                        Text(
                            "Contraseña *",
                            fontSize = 13.sp
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = authState.passwordError != null,
                    supportingText = {
                        authState.passwordError?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    trailingIcon = {
                        if (authState.passwordError != null) Text("⚠️", fontSize = 14.sp)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = inputColors
                )

                // Confirmar contraseña solo al crear una cuenta.
                AnimatedVisibility(visible = mode == AuthMode.REGISTER) {
                    Column {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = confirmPasswordInput,
                            onValueChange = { confirmPasswordInput = it },
                            label = { Text("Confirmar contraseña *", fontSize = 13.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            isError = authState.confirmPasswordError != null,
                            supportingText = {
                                authState.confirmPasswordError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }
                            },
                            trailingIcon = {
                                if (authState.confirmPasswordError != null) Text("⚠️", fontSize = 14.sp)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = inputColors
                        )
                    }
                }

                // Mensaje informativo (ej. contraseña recuperada)
                authState.infoMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = msg,
                        color = AzulDigital,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                authState.errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Botón Principal según modo
                Button(
                    onClick = {
                        if (mode == AuthMode.LOGIN) {
                            userViewModel.iniciarSesion(
                                email = emailInput,
                                password = passwordInput,
                                onSuccess = onLoginSuccess
                            )
                        } else {
                            userViewModel.registrarCuenta(
                                alias = aliasInput,
                                email = emailInput,
                                password = passwordInput,
                                confirmPassword = confirmPasswordInput,
                                onSuccess = onLoginSuccess
                            )
                        }
                    },
                    enabled = !authState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulDigital),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = when (mode) {
                            AuthMode.LOGIN -> if (authState.isLoading) "Ingresando..." else "Iniciar sesión"
                            AuthMode.REGISTER -> if (authState.isLoading) "Creando cuenta..." else "Crear cuenta"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = FondoPrincipal
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        userViewModel.limpiarErrores()
                        mode = if (mode == AuthMode.REGISTER) AuthMode.LOGIN else AuthMode.REGISTER
                    }
                ) {
                    Text(
                        text = if (mode == AuthMode.REGISTER) "¿Ya tienes cuenta? Inicia sesión" else "¿Primera vez? Crear cuenta",
                        fontSize = 12.sp,
                        color = AzulDigital,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (mode == AuthMode.LOGIN) {
                    TextButton(onClick = { mostrarAyudaClave = true }) {
                        Text("¿Olvidaste tu contraseña? Contacta al administrador", fontSize = 11.sp, color = GrisAzulado)
                    }
                }
            }
        }
    }

    if (mostrarAyudaClave) {
        AlertDialog(
            onDismissRequest = { mostrarAyudaClave = false },
            title = { Text("Recuperar contraseña") },
            text = { Text("La recuperación automática por correo aún no está configurada. Contacta al administrador de la aplicación.") },
            confirmButton = {
                TextButton(onClick = { mostrarAyudaClave = false }) { Text("Entendido") }
            }
        )
    }
}
