package cl.duoc.mpazneb.viewmodel

import cl.duoc.mpazneb.asistente
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesionViewModelTest {

    @Test
    fun `iniciar y cerrar sesion`() {
        val viewModel = SesionViewModel()
        assertNull(viewModel.usuarioActual.value)

        viewModel.iniciarSesion(asistente)
        assertEquals(asistente, viewModel.usuarioActual.value)

        val renombrado = asistente.copy(alias = "asistente_nueva")
        viewModel.actualizarUsuario(renombrado)
        assertEquals("asistente_nueva", viewModel.usuarioActual.value?.alias)

        viewModel.cerrarSesion()
        assertNull(viewModel.usuarioActual.value)
    }
}
