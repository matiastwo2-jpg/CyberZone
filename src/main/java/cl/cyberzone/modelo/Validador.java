package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import java.util.List;

/**
 * Metodos de validacion reutilizables (C7). Usa sobrecarga en rango(...).
 */
public final class Validador {

    private Validador() {
    }

    /** Verifica que el texto no este vacio y lo devuelve sin espacios sobrantes. */
    public static String obligatorio(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /** Verifica que un numero entero este dentro de un rango. */
    public static int rango(int valor, int min, int max, String campo) throws DatoInvalidoException {
        if (valor < min || valor > max) {
            throw new DatoInvalidoException("El campo " + campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    /** Sobrecarga: recibe el texto escrito en el formulario, lo convierte y valida el rango. */
    public static int rango(String texto, int min, int max, String campo) throws DatoInvalidoException {
        String valor = obligatorio(texto, campo);
        try {
            return rango(Integer.parseInt(valor), min, max, campo);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo " + campo + " debe ser un numero entero.");
        }
    }

    /** Verifica que el valor pertenezca a una lista cerrada de opciones. */
    public static String opcion(String valor, List<String> opciones, String campo) throws DatoInvalidoException {
        String limpio = obligatorio(valor, campo);
        for (String opcion : opciones) {
            if (opcion.equalsIgnoreCase(limpio)) {
                return opcion;
            }
        }
        throw new DatoInvalidoException("El campo " + campo + " debe ser una de estas opciones: " + opciones + ".");
    }
}
