package cl.oursour.backend.dto;

import cl.oursour.backend.model.Ingrediente;

public record IngredienteResponse(Long id, String nombre, String categoria) {

    public static IngredienteResponse desde(Ingrediente i) {
        return new IngredienteResponse(i.getId(), i.getNombre(), i.getCategoria());
    }
}
