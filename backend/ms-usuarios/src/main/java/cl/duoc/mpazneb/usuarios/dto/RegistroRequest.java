package cl.duoc.mpazneb.usuarios.dto;

import cl.duoc.mpazneb.usuarios.model.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Registro desde la app: la cuenta nace inactiva hasta que el administrador la aprueba
public record RegistroRequest(
        @NotBlank(message = "El alias es obligatorio")
        @Size(min = 3, max = 20, message = "Debe tener entre 3 y 20 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Usa solo letras, números o guion bajo")
        String alias,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 30, message = "Debe tener entre 6 y 30 caracteres")
        String clave,
        @NotNull(message = "El perfil es obligatorio")
        Perfil perfil,
        @NotBlank(message = "La palabra clave es obligatoria")
        @Size(min = 4, max = 30, message = "Debe tener entre 4 y 30 caracteres")
        String palabraClave
) {
}
