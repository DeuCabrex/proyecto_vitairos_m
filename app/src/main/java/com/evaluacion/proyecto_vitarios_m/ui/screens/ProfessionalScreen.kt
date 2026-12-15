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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.remote.AppointmentDto
import com.evaluacion.proyecto_vitarios_m.data.remote.NewProfessionalRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.ProfessionalDto
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.ProfessionalsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalsScreen(
    aliasUsuario: String,
    rolUsuario: RolUsuario,
    viewModel: ProfessionalsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var profesionalParaAgendar by remember { mutableStateOf<ProfessionalDto?>(null) }
    var profesionalEnEdicion by remember { mutableStateOf<ProfessionalDto?>(null) }
    var profesionalAEliminar by remember { mutableStateOf<ProfessionalDto?>(null) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    LaunchedEffect(state.errorMessage, state.infoMessage) {
        state.errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        state.infoMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        if (state.errorMessage != null || state.infoMessage != null) viewModel.clearMessages()
    }

    if (mostrarFormulario) {
        ProfessionalDialog(
            initialProfessional = profesionalEnEdicion,
            isSaving = state.isSaving,
            onDismiss = {
                mostrarFormulario = false
                profesionalEnEdicion = null
            },
            onCreate = { nombre, especialidad, enfoque, disponibilidad ->
                val request = NewProfessionalRequest(nombre, especialidad, enfoque, disponibilidad)
                if (profesionalEnEdicion == null) {
                    viewModel.addProfessional(request, rolUsuario)
                } else {
                    viewModel.updateProfessional(profesionalEnEdicion!!.id, request, rolUsuario)
                }
                mostrarFormulario = false
                profesionalEnEdicion = null
            }
        )
    }

    profesionalAEliminar?.let { professional ->
        AlertDialog(
            onDismissRequest = { profesionalAEliminar = null },
            title = { Text("Eliminar profesional") },
            text = { Text("¿Quieres quitar a ${professional.nombre} de la lista? Las citas anteriores conservarán sus datos.") },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        viewModel.deleteProfessional(professional.id, rolUsuario)
                        profesionalAEliminar = null
                    }
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { profesionalAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    profesionalParaAgendar?.let { profesional ->
        DatePickerDialog(
            onDismissRequest = { profesionalParaAgendar = null },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        val timestamp = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        viewModel.bookAppointment(
                            professional = profesional,
                            aliasUsuario = aliasUsuario,
                            fechaTexto = formatearFechaCalendario(timestamp),
                            timestampMillis = timestamp
                        )
                        profesionalParaAgendar = null
                    }
                ) { Text("Confirmar", color = AzulDigital, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { profesionalParaAgendar = null }) {
                    Text("Cancelar", color = GrisAzulado)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
            .statusBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("← Volver", color = AzulDigital, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Red de Profesionales",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrincipal
            )
            Spacer(modifier = Modifier.weight(1f))
            if (rolUsuario.puedeAdministrarProfesionales()) {
                TextButton(onClick = {
                    profesionalEnEdicion = null
                    mostrarFormulario = true
                }) {
                    Text("+ Agregar", color = AzulDigital, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
        }

        HorizontalDivider(color = FondoSecundario, thickness = 1.dp)

        if (state.isLoading && state.professionals.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulDigital)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item(key = "refresh_data") {
                    TextButton(
                        onClick = { viewModel.load(aliasUsuario) },
                        enabled = !state.isLoading,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                    ) {
                        Text(
                            if (state.isLoading) "Cargando datos..." else "↻ Actualizar datos",
                            color = AzulDigital,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                item(key = "appointments_heading") {
                    Text(
                        if (rolUsuario.puedeAdministrarProfesionales()) "Modo administrador" else "Modo usuario",
                        fontSize = 11.sp,
                        color = GrisAzulado
                    )
                    Text("Mis citas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                }
                if (state.appointments.isEmpty()) {
                    item(key = "no_appointments") {
                        Text("Todavía no tienes citas guardadas.", fontSize = 12.sp, color = GrisAzulado)
                    }
                }
                items(state.appointments, key = { "appointment_${it.id}" }) { cita ->
                    AppointmentCard(
                        appointment = cita,
                        onCancel = { viewModel.cancelAppointment(cita.id, aliasUsuario) }
                    )
                }

                item(key = "professionals_heading") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Profesionales disponibles", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                }
                if (state.professionals.isEmpty() && !state.isLoading) {
                    item(key = "no_professionals") {
                        Text("No se pudieron cargar profesionales. Comprueba que el backend siga ejecutándose y actualiza la pantalla.", fontSize = 12.sp, color = GrisAzulado)
                    }
                }
                items(state.professionals, key = { "professional_${it.id}" }) { profesional ->
                    ProfessionalCard(
                        professional = profesional,
                        isAdmin = rolUsuario.puedeAdministrarProfesionales(),
                        onBook = { profesionalParaAgendar = profesional },
                        onEdit = {
                            profesionalEnEdicion = profesional
                            mostrarFormulario = true
                        },
                        onDelete = { profesionalAEliminar = profesional }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppointmentCard(appointment: AppointmentDto, onCancel: () -> Unit) {
    val active = appointment.estado == "AGENDADA"
    Card(
        colors = CardDefaults.cardColors(containerColor = if (active) MintSuave else FondoSecundario),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (active) "📅 CITA AGENDADA · ${appointment.fechaTexto}" else "CITA CANCELADA · ${appointment.fechaTexto}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CianTexto
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(appointment.professional.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Text(appointment.professional.especialidad, fontSize = 12.sp, color = NavyPrincipal)
            if (active) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(8.dp)) {
                    Text("Cancelar cita", fontSize = 12.sp, color = NavyPrincipal)
                }
            }
        }
    }
}

@Composable
private fun ProfessionalCard(
    professional: ProfessionalDto,
    isAdmin: Boolean,
    onBook: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FondoSecundario),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(professional.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                Surface(color = MintSuave, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        professional.disponibilidad,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CianTexto,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(professional.especialidad, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AzulDigital)
            Text("Enfoque: ${professional.enfoque}", fontSize = 12.sp, color = GrisAzulado)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onBook,
                modifier = Modifier.fillMaxWidth().height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulDigital),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Elegir fecha y agendar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FondoPrincipal)
            }
            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Editar", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                        Text("Eliminar", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfessionalDialog(
    initialProfessional: ProfessionalDto?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var nombre by remember(initialProfessional?.id) { mutableStateOf(initialProfessional?.nombre.orEmpty()) }
    var especialidad by remember(initialProfessional?.id) { mutableStateOf(initialProfessional?.especialidad.orEmpty()) }
    var enfoque by remember(initialProfessional?.id) { mutableStateOf(initialProfessional?.enfoque.orEmpty()) }
    var disponibilidad by remember(initialProfessional?.id) { mutableStateOf(initialProfessional?.disponibilidad.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialProfessional == null) "Agregar profesional" else "Editar profesional") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(especialidad, { especialidad = it }, label = { Text("Especialidad") }, singleLine = true)
                OutlinedTextField(enfoque, { enfoque = it }, label = { Text("Enfoque") }, singleLine = true)
                OutlinedTextField(disponibilidad, { disponibilidad = it }, label = { Text("Disponibilidad") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving && nombre.isNotBlank() && especialidad.isNotBlank()
                    && enfoque.isNotBlank() && disponibilidad.isNotBlank(),
                onClick = { onCreate(nombre.trim(), especialidad.trim(), enfoque.trim(), disponibilidad.trim()) }
            ) { Text(if (isSaving) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

private fun formatearFechaCalendario(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}
