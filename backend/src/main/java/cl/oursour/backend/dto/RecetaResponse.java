package cl.oursour.backend.dto;

import cl.oursour.backend.model.Ingrediente;
import cl.oursour.backend.model.Receta;

import java.util.stream.Collectors;

// Misma forma que la clase Receta de la app:
// ingredienteIds = "1,4" (ids separados por coma) y pasos = un paso por línea
public record RecetaResponse(Long id, String titulo, String descripcion, String pasos,
                             Long productoId, String ingredienteIds) {

    public static RecetaResponse desde(Receta r) {
        String ids = r.getIngredientes().stream()
                .map(Ingrediente::getId)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        return new RecetaResponse(r.getId(), r.getTitulo(), r.getDescripcion(), r.getPasos(),
                r.getProducto().getId(), ids);
    }
}
