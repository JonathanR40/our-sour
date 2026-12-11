package cl.oursour.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "Ingresa tu RUT") String rut,
        @NotBlank @Size(min = 3, message = "Ingresa tu nombre completo") String nombre,
        @NotBlank @Email(message = "Correo inválido") String mail,
        @NotBlank @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres") String pass) {
}
