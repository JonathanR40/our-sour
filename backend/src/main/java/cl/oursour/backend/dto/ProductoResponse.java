package cl.oursour.backend.dto;

import cl.oursour.backend.model.Producto;

public record ProductoResponse(Long id, String nombre, String descripcion, int precio, int stock) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(),
                p.getDescripcion() == null ? "" : p.getDescripcion(), p.getPrecio(), p.getStock());
    }
}
