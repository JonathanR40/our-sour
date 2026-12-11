package cl.oursour.backend.exception;

// Correo o contraseña incorrectos. Se traduce a 401 Unauthorized
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
