package cl.duoc.mpazneb.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Modificación del propio perfil: siempre se pide la contraseña actual.
// nuevaClave y nuevaPalabraClave son opcionales (vacías = no se cambian).
public record PerfilRequest(
        @NotBlank(message = "El alias es obligatorio")
        @Size(min = 3, max = 20, message = "Debe tener entre 3 y 20 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Usa solo letras, números o guion bajo")
        String alias,
        @NotBlank(message = "Ingresa tu contraseña actual") String claveActual,
        String nuevaClave,
        String nuevaPalabraClave
) {
}
