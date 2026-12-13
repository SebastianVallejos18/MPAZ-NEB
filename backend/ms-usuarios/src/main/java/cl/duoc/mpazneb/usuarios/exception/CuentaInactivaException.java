package cl.duoc.mpazneb.usuarios.exception;

// La cuenta existe y la contraseña es correcta, pero no está aprobada o fue desactivada (responde 403)
public class CuentaInactivaException extends RuntimeException {
    public CuentaInactivaException(String mensaje) {
        super(mensaje);
    }
}
