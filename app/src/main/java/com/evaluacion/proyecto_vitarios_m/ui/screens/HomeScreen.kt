package com.evaluacion.proyecto_vitarios_m.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evaluacion.proyecto_vitarios_m.R
import com.evaluacion.proyecto_vitarios_m.data.local.entity.CheckInEntity
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteRepository
import com.evaluacion.proyecto_vitarios_m.data.remote.AppointmentDto
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    aliasUsuario: String,
    ultimoCheckIn: CheckInEntity? = null,
    totalCheckIns: Int = 0,
    horaAgendada: AppointmentDto? = null,
    esAdministrador: Boolean = false,
    onNavigateToCheckIn: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToChat: () -> Unit,
    onNavigateToCrisis: () -> Unit,
    onNavigateToProfessionals: () -> Unit,
    onNavigateToUsers: () -> Unit = {},
    onLogout: () -> Unit
) {
    val esCheckInDeHoy = ultimoCheckIn?.let { esMismoDia(it.timestamp, System.currentTimeMillis()) } ?: false
    val scope = rememberCoroutineScope()

    val remoteRepository = remember { RemoteRepository() }
    var consejoTexto by remember { mutableStateOf("Cargando frase del día...") }
    var consejoAutor by remember { mutableStateOf("") }
    var cargandoConsejo by remember { mutableStateOf(true) }

    suspend fun cargarConsejoExterno() {
        cargandoConsejo = true
        try {
            val frase = remoteRepository.getDailyQuote()
            consejoTexto = frase.quote
            consejoAutor = frase.author
        } catch (e: Exception) {
            consejoTexto = "Tómate unos minutos hoy para respirar profundo y hacer una pausa consciente."
            consejoAutor = "VITAIROS-M (Modo Offline)"
        } finally {
            cargandoConsejo = false
        }
    }
    LaunchedEffect(Unit) {
        cargarConsejoExterno()
    }

    Scaffold(
        containerColor = FondoPrincipal,
        bottomBar = {
            NavigationBar(
                containerColor = FondoSecundario,
                contentColor = NavyPrincipal
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("🏠", fontSize = 16.sp) },
                    label = { Text("Inicio", fontSize = 10.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToCheckIn,
                    icon = { Text("🌱", fontSize = 16.sp) },
                    label = { Text("Check-in", fontSize = 10.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToChat,
                    icon = { Text("💬", fontSize = 16.sp) },
                    label = { Text("Chat", fontSize = 10.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfessionals,
                    icon = { Text("🩺", fontSize = 16.sp) },
                    label = { Text("Profesionales", fontSize = 10.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToHistory,
                    icon = { Text("📖", fontSize = 16.sp) },
                    label = { Text("Historial", fontSize = 10.sp, maxLines = 1) }
                )
                if (esAdministrador) {
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToUsers,
                        icon = { Text("👥", fontSize = 16.sp) },
                        label = { Text("Usuarios", fontSize = 9.sp, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPrincipal)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.vitairos_m_logo),
                    contentDescription = "Logo VITAIROS-M",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(148.dp)
                        .height(38.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hola, $aliasUsuario 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrincipal
                )
                Text(
                    text = "Resumen de tu jornada en VITAIROS-M.",
                    fontSize = 12.sp,
                    color = GrisAzulado
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Check-in del día
            Card(
                colors = CardDefaults.cardColors(containerColor = FondoSecundario),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (ultimoCheckIn != null) onNavigateToHistory() else onNavigateToCheckIn()
                    }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (esCheckInDeHoy) "CHECK-IN DEL DÍA" else "ÚLTIMO CHECK-IN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CianTexto,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = if (totalCheckIns > 0) "Total: $totalCheckIns" else "Sin registros",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GrisAzulado
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (ultimoCheckIn != null) {
                        Text(
                            text = moodResumenTexto(ultimoCheckIn.moodId),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrincipal
                        )
                        if (ultimoCheckIn.category.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Área: ${ultimoCheckIn.category}",
                                fontSize = 12.sp,
                                color = AzulDigital,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (ultimoCheckIn.note.isNotBlank()) {
                                "“${ultimoCheckIn.note}” · ${formatearHoraCorta(ultimoCheckIn.timestamp)}"
                            } else {
                                "Registrado el ${formatearHoraCorta(ultimoCheckIn.timestamp)}"
                            },
                            fontSize = 12.sp,
                            color = GrisAzulado
                        )
                    } else {
                        Text(
                            text = "Aún no has registrado tu check-in de hoy.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrincipal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Toca la pestaña Check-in abajo para registrar cómo te sientes.",
                            fontSize = 12.sp,
                            color = GrisAzulado
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Profesional agendado
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (horaAgendada != null) MintSuave else AzulSuave
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToProfessionals() }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PROFESIONAL AGENDADO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CianTexto,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (horaAgendada != null) {
                        Text(
                            text = horaAgendada.professional.nombre,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrincipal
                        )
                        Text(
                            text = horaAgendada.professional.especialidad,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AzulDigital
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "📅 Fecha seleccionada: ${horaAgendada.fechaTexto}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrincipal
                        )
                    } else {
                        Text(
                            text = "No tienes una hora agendada aún.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrincipal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ve a Profesionales en la barra inferior para elegir especialista y fecha.",
                            fontSize = 12.sp,
                            color = GrisAzulado
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = FondoSecundario),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CONSEJO DEL DÍA · API EXTERNA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CianTexto,
                            letterSpacing = 0.8.sp
                        )
                        TextButton(
                            onClick = {
                                if (!cargandoConsejo) {
                                    scope.launch { cargarConsejoExterno() }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(
                                text = if (cargandoConsejo) "Actualizando..." else "↻ Otro",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulDigital
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "“$consejoTexto”",
                        fontSize = 13.sp,
                        color = NavyPrincipal,
                        lineHeight = 18.sp
                    )
                    if (consejoAutor.isNotBlank()) {
                        Text(
                            text = "— $consejoAutor",
                            fontSize = 11.sp,
                            color = GrisAzulado,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onNavigateToCrisis,
                colors = ButtonDefaults.buttonColors(containerColor = MintSuave),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = "🚨 Ayuda Urgente",
                    color = CianTexto,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onLogout,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Cerrar Sesión", color = GrisAzulado, fontSize = 12.sp)
            }
        }
    }
}

private fun esMismoDia(ts1: Long, ts2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = ts1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = ts2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun moodResumenTexto(moodId: Int): String {
    return when (moodId) {
        1 -> "😫 Muy mal"
        2 -> "🙁 Mal"
        3 -> "😐 Regular"
        4 -> "🙂 Bien"
        5 -> "😄 Excelente"
        else -> "Sin estado"
    }
}

private fun formatearHoraCorta(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
