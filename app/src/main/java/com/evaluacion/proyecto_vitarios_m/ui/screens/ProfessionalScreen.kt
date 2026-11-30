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
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Profesional(
    val id: Int,
    val nombre: String,
    val especialidad: String,
    val enfoque: String,
    val disponibilidad: String
)

data class HoraAgendada(
    val profesional: Profesional,
    val fechaTexto: String,
    val timestampMillis: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalsScreen(
    horaAgendadaActual: HoraAgendada? = null,
    onHoraAgendada: (HoraAgendada?) -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val profesionales = listOf(
        Profesional(1, "Dra. Camila Fuentes", "Psicóloga Clínica", "Terapia Cognitivo-Conductual", "Disponible Hoy"),
        Profesional(2, "Ps. Mateo Silva", "Especialista en Ansiedad", "Mindfulness y Manejo del Estrés", "Mañana a las 15:00"),
        Profesional(3, "Dra. Valentina Ríos", "Terapeuta Adulto Joven", "Psicoterapia Humanista", "Jueves desde las 10:00")
    )

    var profesionalParaAgendar by remember { mutableStateOf<Profesional?>(null) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    profesionalParaAgendar?.let { profSeleccionado ->
        DatePickerDialog(
            onDismissRequest = { profesionalParaAgendar = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        val fechaFormateada = formatearFechaCalendario(millis)
                        val nuevaCita = HoraAgendada(
                            profesional = profSeleccionado,
                            fechaTexto = fechaFormateada,
                            timestampMillis = millis
                        )
                        onHoraAgendada(nuevaCita)
                        profesionalParaAgendar = null
                        Toast.makeText(
                            context,
                            "Hora agendada con ${profSeleccionado.nombre} el $fechaFormateada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text("Confirmar", color = AzulDigital, fontWeight = FontWeight.Bold)
                }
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
        }

        HorizontalDivider(color = FondoSecundario, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            horaAgendadaActual?.let { cita ->
                item(key = "cita_activa") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MintSuave),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "📅 CITA PROGRAMADA · ${cita.fechaTexto}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CianTexto
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cita.profesional.nombre,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrincipal
                            )
                            Text(
                                text = cita.profesional.especialidad,
                                fontSize = 12.sp,
                                color = NavyPrincipal
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    onHoraAgendada(null)
                                    Toast.makeText(context, "Cita cancelada", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Cancelar hora", fontSize = 12.sp, color = NavyPrincipal)
                            }
                        }
                    }
                }
            }

            items(profesionales, key = { it.id }) { prof ->
                val esAgendado = horaAgendadaActual?.profesional?.id == prof.id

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
                            Text(
                                text = prof.nombre,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrincipal
                            )
                            Surface(
                                color = MintSuave,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = prof.disponibilidad,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CianTexto,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = prof.especialidad,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AzulDigital
                        )

                        Text(
                            text = "Enfoque: ${prof.enfoque}",
                            fontSize = 12.sp,
                            color = GrisAzulado
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { profesionalParaAgendar = prof },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulDigital),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (esAgendado) "Cambiar fecha (${horaAgendadaActual.fechaTexto})" else "Elegir fecha y agendar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = FondoPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatearFechaCalendario(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}