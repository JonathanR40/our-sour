package cl.oursour.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// El carrito que la app arma en Room se envía así al confirmar:
// {"items":[{"productoId":1,"cantidad":2},{"productoId":3,"cantidad":1}]}
public record PedidoRequest(@NotEmpty(message = "Tu carrito está vacío") List<@Valid Item> items) {

    public record Item(
            @NotNull Long productoId,
            @Min(value = 1, message = "La cantidad mínima es 1") int cantidad) {
    }
}
