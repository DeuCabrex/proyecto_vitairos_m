package com.evaluacion.proyecto_vitarios_m.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evaluacion.proyecto_vitarios_m.ui.screens.ChatScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.CheckInScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.CrisisScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.HistoryScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.HomeScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.HoraAgendada
import com.evaluacion.proyecto_vitarios_m.ui.screens.LoginScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.OnboardingScreen
import com.evaluacion.proyecto_vitarios_m.ui.screens.ProfessionalsScreen
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.ChatViewModel
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.CheckInViewModel
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.UserViewModel

enum class Pantalla {
    ONBOARDING,
    LOGIN,
    HOME,
    CHECKIN,
    HISTORIAL,
    CHAT,
    CRISIS,
    PROFESIONALES
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    var pantallaActual by remember { mutableStateOf(Pantalla.ONBOARDING) }
    var aliasUsuario by remember { mutableStateOf("Usuario Demo") }
    var horaAgendada by remember { mutableStateOf<HoraAgendada?>(null) }

    val checkInViewModel: CheckInViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val usuarioGuardado by userViewModel.userState.collectAsState()
    val aliasFinal = usuarioGuardado?.alias ?: aliasUsuario

    when (pantallaActual) {
        Pantalla.ONBOARDING -> {
            OnboardingScreen(
                onNavigateToHome = {
                    pantallaActual = Pantalla.LOGIN
                }
            )
        }

        Pantalla.LOGIN -> {
            LoginScreen(
                onLoginSuccess = { alias ->
                    aliasUsuario = alias
                    userViewModel.guardarUsuario(alias)
                    pantallaActual = Pantalla.HOME
                }
            )
        }

        Pantalla.HOME -> {
            val checkIns by checkInViewModel.allCheckIns.collectAsState()
            HomeScreen(
                aliasUsuario = aliasFinal,
                ultimoCheckIn = checkIns.firstOrNull(),
                totalCheckIns = checkIns.size,
                horaAgendada = horaAgendada,
                onNavigateToCheckIn = {
                    pantallaActual = Pantalla.CHECKIN
                },
                onNavigateToHistory = {
                    pantallaActual = Pantalla.HISTORIAL
                },
                onNavigateToChat = {
                    pantallaActual = Pantalla.CHAT
                },
                onNavigateToCrisis = {
                    pantallaActual = Pantalla.CRISIS
                },
                onNavigateToProfessionals = {
                    pantallaActual = Pantalla.PROFESIONALES
                },
                onLogout = {
                    pantallaActual = Pantalla.LOGIN
                }
            )
        }

        Pantalla.CHECKIN -> {
            CheckInScreen(
                viewModel = checkInViewModel,
                onNavigateBack = {
                    pantallaActual = Pantalla.HOME
                },
                onNavigateToHistory = {
                    pantallaActual = Pantalla.HISTORIAL
                }
            )
        }

        Pantalla.HISTORIAL -> {
            val checkIns by checkInViewModel.allCheckIns.collectAsState()
            LaunchedEffect(Unit) {
                checkInViewModel.sincronizarDesdeBackend()
            }
            HistoryScreen(
                checkIns = checkIns,
                onNavigateBack = {
                    pantallaActual = Pantalla.CHECKIN
                }
            )
        }

        Pantalla.CHAT -> {
            val chatMessages by chatViewModel.messages.collectAsState()
            ChatScreen(
                viewModel = chatViewModel,
                messagesList = chatMessages,
                onNavigateBack = {
                    pantallaActual = Pantalla.HOME
                }
            )
        }

        Pantalla.CRISIS -> {
            CrisisScreen(
                onNavigateBack = {
                    pantallaActual = Pantalla.HOME
                }
            )
        }

        Pantalla.PROFESIONALES -> {
            ProfessionalsScreen(
                horaAgendadaActual = horaAgendada,
                onHoraAgendada = { nuevaCita ->
                    horaAgendada = nuevaCita
                },
                onNavigateBack = {
                    pantallaActual = Pantalla.HOME
                }
            )
        }
    }
}