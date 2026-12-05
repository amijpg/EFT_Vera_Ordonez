package cl.duoc.arte.dao;

//Cuando algo falla, el usuario ve un mensaje entendible y no uno técnico.
public class PersistenciaException extends RuntimeException {

    // Para cuando nosotros detectamos el problema (ejemplo: "Código inexistente").
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    // Para cuando el problema viene de la base de datos. Guardamos nuestro mensaje y también el error original, por si necesitamos revisar qué pasó.
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}