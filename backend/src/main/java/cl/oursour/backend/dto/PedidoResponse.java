package cl.oursour.backend.dto;

import cl.oursour.backend.model.Pedido;
import cl.oursour.backend.model.PedidoDetalle;

import java.time.ZoneId;
import java.util.List;

// fecha va en milisegundos (Long), igual que la clase Pedido de la app
public record PedidoResponse(Long id, Long usuarioId, int total, String estado, long fecha,
                             List<Detalle> detalles) {

    public record Detalle(Long id, Long pedidoId, Long productoId, String nombre, int cantidad, int precio) {

        static Detalle desde(PedidoDetalle d) {
            return new Detalle(d.getId(), d.getPedido().getId(), d.getProductoId(), d.getNombre(),
                    d.getCantidad(), d.getPrecio());
        }
    }

    public static PedidoResponse desde(Pedido p) {
        long millis = p.getFecha().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return new PedidoResponse(p.getId(), p.getUsuario().getId(), p.getTotal(), p.getEstado(), millis,
                p.getDetalles().stream().map(Detalle::desde).toList());
    }
}
