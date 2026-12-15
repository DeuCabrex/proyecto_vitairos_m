package com.evaluacion.proyecto_vitarios_m.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.remote.AdminUserDto
import com.evaluacion.proyecto_vitarios_m.data.remote.UpdateUserRequest
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.AdminUsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    currentEmail: String,
    role: RolUsuario,
    viewModel: AdminUsersViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var userToEdit by remember { mutableStateOf<AdminUserDto?>(null) }
    var userToDelete by remember { mutableStateOf<AdminUserDto?>(null) }

    LaunchedEffect(role.nombreRol) { viewModel.load(role) }
    LaunchedEffect(state.errorMessage, state.infoMessage) {
        state.errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        state.infoMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        if (state.errorMessage != null || state.infoMessage != null) viewModel.clearMessages()
    }

    userToEdit?.let { user ->
        EditAccountDialog(
            user = user,
            isSaving = state.isSaving,
            onDismiss = { userToEdit = null },
            onSave = { request ->
                viewModel.update(user, request, role)
                userToEdit = null
            }
        )
    }

    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Eliminar cuenta") },
            text = { Text("¿Eliminar la cuenta de ${user.alias} (${user.email})? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        viewModel.delete(user, role)
                        userToDelete = null
                    }
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { userToDelete = null }) { Text("Cancelar") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) { Text("← Volver", color = AzulDigital) }
            Spacer(Modifier.weight(1f))
            Text("Administrar usuarios", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { viewModel.load(role) }, enabled = !state.isLoading) {
                Text("↻", fontSize = 18.sp, color = AzulDigital)
            }
        }
        HorizontalDivider(color = FondoSecundario)

        if (state.isLoading && state.users.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulDigital)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    Text("Cuentas guardadas en la base de datos", fontSize = 13.sp, color = GrisAzulado)
                    Spacer(Modifier.height(4.dp))
                }
                if (state.users.isEmpty() && !state.isLoading) {
                    item { Text("No hay usuarios disponibles.", color = GrisAzulado, fontSize = 13.sp) }
                }
                items(state.users, key = { it.id }) { user ->
                    UserAdminCard(
                        user = user,
                        isCurrentUser = user.email.equals(currentEmail, ignoreCase = true),
                        onEdit = { userToEdit = user },
                        onDelete = { userToDelete = user }
                    )
                }
            }
        }
    }
}

@Composable
private fun UserAdminCard(
    user: AdminUserDto,
    isCurrentUser: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = FondoSecundario)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(user.alias, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Text(user.email, fontSize = 12.sp, color = GrisAzulado)
            Spacer(Modifier.height(4.dp))
            Surface(color = MintSuave, shape = RoundedCornerShape(8.dp)) {
                Text(user.rol, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), fontSize = 11.sp, color = CianTexto)
            }
            Spacer(Modifier.height(8.dp))
            if (isCurrentUser) {
                Text("Cuenta de la sesión actual", fontSize = 11.sp, color = GrisAzulado)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Editar") }
                    OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditAccountDialog(
    user: AdminUserDto,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (UpdateUserRequest) -> Unit
) {
    var alias by remember(user.id) { mutableStateOf(user.alias) }
    var email by remember(user.id) { mutableStateOf(user.email) }
    var role by remember(user.id) { mutableStateOf(user.rol) }
    var password by remember(user.id) { mutableStateOf("") }
    var roleMenuExpanded by remember { mutableStateOf(false) }
    val availableRoles = listOf("PACIENTE", "PROFESIONAL", "FAMILIAR", "ADMIN")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar cuenta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(alias, { alias = it }, label = { Text("Nombre o alias") }, singleLine = true)
                OutlinedTextField(email, { email = it }, label = { Text("Correo") }, singleLine = true)
                ExposedDropdownMenuBox(
                    expanded = roleMenuExpanded,
                    onExpandedChange = { roleMenuExpanded = !roleMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rol") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = roleMenuExpanded,
                        onDismissRequest = { roleMenuExpanded = false }
                    ) {
                        availableRoles.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    role = option
                                    roleMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Nueva contraseña (opcional)") },
                    supportingText = { Text("Déjala vacía para conservar la actual.") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving && alias.isNotBlank() && email.contains("@"),
                onClick = {
                    onSave(UpdateUserRequest(alias.trim(), email.trim(), role, password.takeIf { it.isNotBlank() }))
                }
            ) { Text(if (isSaving) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
