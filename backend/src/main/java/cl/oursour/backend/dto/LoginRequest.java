package cl.oursour.backend.dto;

import jakarta.validation.constraints.NotBlank;

// DTO = Data Transfer Object: la forma del JSON que llega desde la app
// {"mail":"admin@oursour.cl","pass":"admin"}
public record LoginRequest(
        @NotBlank(message = "Ingresa tu correo") String mail,
        @NotBlank(message = "Ingresa tu contraseña") String pass) {
}
