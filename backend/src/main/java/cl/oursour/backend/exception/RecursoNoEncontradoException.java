package cl.oursour.backend.exception;

// Se traduce a 404 Not Found
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
