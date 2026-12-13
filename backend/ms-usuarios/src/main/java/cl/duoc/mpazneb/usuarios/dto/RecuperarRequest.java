package cl.duoc.mpazneb.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Recuperación de contraseña con la palabra clave definida al registrarse
public record RecuperarRequest(
        @NotBlank(message = "El alias es obligatorio") String alias,
        @NotBlank(message = "La palabra clave es obligatoria") String palabraClave,
        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 6, max = 30, message = "Debe tener entre 6 y 30 caracteres")
        String nuevaClave
) {
}
