package cl.oursour.backend.dto;

import java.util.Map;

// Formato común de todos los errores: {"estado":409,"mensaje":"...","campos":{...}}
// La app (remote/ErrorApi.kt) lee "mensaje" o el primer valor de "campos" y lo muestra.
public record ErrorResponse(int estado, String mensaje, Map<String, String> campos) {
}
