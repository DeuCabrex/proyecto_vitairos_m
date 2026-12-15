package com.evaluacion.proyecto_vitarios_m

import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun `validateName rechaza vacio o menor a 3 caracteres y acepta valido`() {
        assertFalse(AuthValidator.validateName("").isValid)
        assertFalse(AuthValidator.validateName("Jo").isValid)
        val ok = AuthValidator.validateName("Joan Lara")
        assertTrue(ok.isValid)
        assertNull(ok.errorMessage)
    }

    @Test
    fun `validateEmail detecta formatos invalidos y acepta correo valido`() {
        assertFalse(AuthValidator.validateEmail("").isValid)
        assertFalse(AuthValidator.validateEmail("joan.duoc.cl").isValid)
        assertTrue(AuthValidator.validateEmail("joan@duocuc.cl").isValid)
    }

    @Test
    fun `validatePassword exige minimo 6 caracteres y al menos un numero`() {
        assertFalse(AuthValidator.validatePassword("123").isValid)
        assertFalse(AuthValidator.validatePassword("abcdef").isValid)
        assertTrue(AuthValidator.validatePassword("vitairos1").isValid)
    }

    @Test
    fun `validatePasswordMatch verifica igualdad de claves`() {
        assertFalse(AuthValidator.validatePasswordMatch("abc123", "abc124").isValid)
        assertTrue(AuthValidator.validatePasswordMatch("abc123", "abc123").isValid)
    }
}