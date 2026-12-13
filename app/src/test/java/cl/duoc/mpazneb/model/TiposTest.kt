package cl.duoc.mpazneb.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Los textos que llegan desde los microservicios se convierten a las sealed classes de la app
class TiposTest {

    @Test
    fun `cada clave se convierte a su tipo y vuelve a la misma clave`() {
        Perfil.todos()
            .forEach { assertEquals(it, Perfil.desde(it.clave)) }
        listOf(Modulo.Lectura, Modulo.Matematica)
            .forEach { assertEquals(it, Modulo.desde(it.clave)) }
        listOf(Dificultad.Facil, Dificultad.Media, Dificultad.Dificil)
            .forEach { assertEquals(it, Dificultad.desde(it.clave)) }
        listOf(EstadoActividad.Borrador, EstadoActividad.Disponible, EstadoActividad.Desactivada)
            .forEach { assertEquals(it, EstadoActividad.desde(it.clave)) }
        listOf(EstadoAsignacion.Pendiente, EstadoAsignacion.EnDesarrollo, EstadoAsignacion.Finalizada)
            .forEach { assertEquals(it, EstadoAsignacion.desde(it.clave)) }
    }

    @Test
    fun `existen cuatro perfiles con etiqueta y descripcion propias`() {
        assertEquals(4, Perfil.todos().size)
        assertEquals(4, Perfil.todos().map { it.etiqueta }.toSet().size)
        Perfil.todos().forEach { assertTrue(it.descripcion.isNotBlank()) }
    }

    @Test
    fun `polimorfismo solo docente y asistente se registran desde la app`() {
        assertEquals(listOf(Perfil.Docente, Perfil.Asistente), Perfil.todos().filter { it.seRegistraDesdeApp })
    }

    @Test
    fun `polimorfismo solo el estudiante ingresa sin contrasena`() {
        assertFalse(Perfil.Estudiante.ingresaConClave)
        assertTrue(Perfil.Administrador.ingresaConClave)
        assertTrue(Perfil.Docente.ingresaConClave)
        assertTrue(Perfil.Asistente.ingresaConClave)
    }

    @Test
    fun `tema desde clave y valores por defecto`() {
        TemaApp.todos().forEach { assertEquals(it, TemaApp.desde(it.clave)) }
        assertEquals(TemaApp.Sistema, TemaApp.desde(null))
        assertEquals(TemaApp.Sistema, TemaApp.desde("OTRO"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `una clave desconocida lanza error`() {
        Perfil.desde("PROFESOR")
    }
}
