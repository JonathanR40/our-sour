package cl.oursour.backend.exception;

// Regla del negocio que no se cumple (correo repetido, sin stock...). Se traduce a 409 Conflict
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
