package cl.duoc.mpazneb.usuarios.exception;

// Datos de acceso incorrectos (responde 401)
public class NoAutorizadoException extends RuntimeException {
    public NoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}
