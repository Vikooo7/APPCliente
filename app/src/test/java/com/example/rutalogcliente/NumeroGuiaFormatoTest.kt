package com.example.rutalogcliente

import com.example.rutalogcliente.model.NumeroGuia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumeroGuiaFormatoTest {

    @Test
    fun `normalizar convierte a mayusculas y quita guiones`() {
        assertEquals("RLP263000306", NumeroGuia.normalizar("rlp-26-300030-6"))
    }

    @Test
    fun `normalizar elimina espacios y simbolos dejando solo letras y digitos`() {
        assertEquals("RLP263000306", NumeroGuia.normalizar(" rlp 26-300030 / 6 "))
        assertEquals("", NumeroGuia.normalizar("---   "))
    }

    @Test
    fun `correlativo extrae el numero central de una guia valida`() {
        assertEquals(300030, NumeroGuia.correlativo("RLP-26-300030-6"))
    }

    @Test
    fun `correlativo devuelve null cuando el formato es invalido`() {
        assertNull(NumeroGuia.correlativo("abc"))
        assertNull(NumeroGuia.correlativo(""))
        assertNull(NumeroGuia.correlativo("RLP-26-abc-6"))
        assertNull(NumeroGuia.correlativo("RLP-26"))
    }
}
