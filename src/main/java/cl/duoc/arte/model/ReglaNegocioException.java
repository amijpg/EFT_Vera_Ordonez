package cl.duoc.arte.model;

// esta clase sirve para mostrar los mensajes de los errores
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) {
        super(message);
    }
    public ReglaNegocioException(String mensaje, Throwable causa){super(mensaje,causa);}
}
