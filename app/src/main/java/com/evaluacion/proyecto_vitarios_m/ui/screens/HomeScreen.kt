package com.evaluacion.proyecto_vitarios_m.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evaluacion.proyecto_vitarios_m.R
import com.evaluacion.proyecto_vitarios_m.data.local.entity.CheckInEntity
import com.evaluacion.proyecto_vitarios_m.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    aliasUsuario: String,
    ultimoCheckIn: CheckInEntity? = null,
    totalCheckIns: Int = 0,
    onNavigateToCheckIn: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToChat: () -> Unit,
    onNavigateToCrisis: () -> Unit,
    onNavigateToProfessionals: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(id = R.drawable.vitairos_m_logo),
                    contentDescription = "Logo VITAIROS-M",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(154.dp)
                        .height(40.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hola, $aliasUsuario 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrincipal
                )
                Text(
                    text = "Tómate un momento para revisar cómo estás hoy.",
                    fontSize = 12.sp,
                    color = GrisAzulado
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onNavigateToCrisis,
                colors = ButtonDefaults.buttonColors(containerColor = MintSuave),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "🚨 Ayuda Urgente",
                    color = CianTexto,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MintSuave.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToHistory() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ultimoCheckIn != null) {
                            "ÚLTIMO REGISTRO · ${moodResumenTexto(ultimoCheckIn.moodId)}"
                        } else {
                            "TU ESPACIO PERSONAL"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CianTexto,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (ultimoCheckIn != null) {
                            if (ultimoCheckIn.note.isNotBlank()) {
                                "“${ultimoCheckIn.note}”"
                            } else {
                                "Registrado el ${formatearHoraCorta(ultimoCheckIn.timestamp)}"
                            }
                        } else {
                            "Aún no tienes registros. Haz tu primer check-in del día."
                        },
                        fontSize = 12.sp,
                        color = NavyPrincipal,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (totalCheckIns > 0) "Historial ($totalCheckIns) →" else "Ver →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CianTexto
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = FondoSecundario),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "REGISTRO EMOCIONAL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CianTexto,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "¿Cómo te sientes en este momento?",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrincipal
                )
                Text(
                    text = "Identifica patrones y reflexiona sobre tu jornada.",
                    fontSize = 12.sp,
                    color = GrisAzulado
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToCheckIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulDigital),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Registrar cómo me siento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = FondoPrincipal
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = AzulSuave),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "ORIENTACIÓN GUIADA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CianTexto,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Hablar con VITAIROS-M",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrincipal
                )
                Text(
                    text = "Recibe contención o sugerencias de autocuidado.",
                    fontSize = 12.sp,
                    color = GrisAzulado
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onNavigateToChat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    border = BorderStroke(1.dp, AzulDigital),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Iniciar conversación",
                        color = NavyPrincipal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = FondoSecundario),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "RED PROFESIONAL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CianTexto,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Especialistas y Citas",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrincipal
                )
                Text(
                    text = "Explora la red de apoyo profesional disponible.",
                    fontSize = 12.sp,
                    color = GrisAzulado
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onNavigateToProfessionals,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    border = BorderStroke(1.dp, GrisAzulado.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Ver profesionales",
                        color = NavyPrincipal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Cerrar Sesión", color = GrisAzulado, fontSize = 12.sp)
        }
    }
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