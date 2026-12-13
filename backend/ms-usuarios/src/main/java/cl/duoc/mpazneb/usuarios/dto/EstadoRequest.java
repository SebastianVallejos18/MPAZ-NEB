package cl.duoc.mpazneb.usuarios.dto;

import jakarta.validation.constraints.NotNull;

// El administrador aprueba (true) o desactiva (false) una cuenta
public record EstadoRequest(
        @NotNull(message = "Falta el estado") Boolean activo
) {
}
