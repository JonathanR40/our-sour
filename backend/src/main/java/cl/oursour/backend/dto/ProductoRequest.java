package cl.oursour.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProductoRequest(
        @NotBlank(message = "Ingresa el nombre comercial") String nombre,
        String descripcion,
        @Min(value = 1, message = "Ingresa un precio válido") int precio,
        @Min(value = 0, message = "El stock no puede ser negativo") int stock) {
}
