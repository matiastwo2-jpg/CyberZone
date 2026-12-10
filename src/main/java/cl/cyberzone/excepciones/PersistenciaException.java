package cl.cyberzone.excepciones;

/**
 * Se lanza cuando falla una operacion contra la base de datos.
 * Envuelve la SQLException para que el controlador no dependa de JDBC.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
