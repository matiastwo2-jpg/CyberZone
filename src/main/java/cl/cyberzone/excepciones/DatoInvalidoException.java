package cl.cyberzone.excepciones;

/**
 * Se lanza cuando un dato ingresado no cumple su regla de validacion
 * (vacio, fuera de rango, fuera de la lista de opciones o con formato incorrecto).
 * El mensaje siempre indica que debe corregir el usuario.
 */
public class DatoInvalidoException extends Exception {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
