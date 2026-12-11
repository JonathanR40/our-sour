package cl.oursour.backend.dto;

import jakarta.validation.constraints.NotBlank;

// {"estado":"En preparación"}
public record EstadoRequest(@NotBlank(message = "Indica el estado") String estado) {
}
