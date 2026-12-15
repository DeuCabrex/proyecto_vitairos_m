package com.evaluacion.proyecto_vitarios_m

import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun `Paciente tiene permisos de checkIn y crisis pero no panel ni admin`() {
        val rol = RolUsuario.fromString("PACIENTE")
        assertEquals("PACIENTE", rol.nombreRol)
        assertTrue(rol.puedeRegistrarCheckIn())
        assertTrue(rol.puedeVerAlertasCrisis())
        assertFalse(rol.puedeVerPanelProfesional())
        assertFalse(rol.puedeAdministrarUsuarios())
        assertFalse(rol.puedeAdministrarProfesionales())
    }

    @Test
    fun `Profesional accede a panel profesional y crisis`() {
        val rol = RolUsuario.fromString("PROFESIONAL")
        assertFalse(rol.puedeRegistrarCheckIn())
        assertTrue(rol.puedeVerPanelProfesional())
        assertTrue(rol.puedeVerAlertasCrisis())
        assertFalse(rol.puedeAdministrarUsuarios())
        assertFalse(rol.puedeAdministrarProfesionales())
    }

    @Test
    fun `Familiar solo accede a alertas de crisis`() {
        val rol = RolUsuario.fromString("FAMILIAR")
        assertFalse(rol.puedeRegistrarCheckIn())
        assertFalse(rol.puedeVerPanelProfesional())
        assertTrue(rol.puedeVerAlertasCrisis())
        assertFalse(rol.puedeAdministrarUsuarios())
        assertFalse(rol.puedeAdministrarProfesionales())
    }

    @Test
    fun `Administrador tiene todos los privilegios habilitados`() {
        val rol = RolUsuario.fromString("ADMIN")
        assertTrue(rol.puedeRegistrarCheckIn())
        assertTrue(rol.puedeVerPanelProfesional())
        assertTrue(rol.puedeVerAlertasCrisis())
        assertTrue(rol.puedeAdministrarUsuarios())
        assertTrue(rol.puedeAdministrarProfesionales())
    }
}