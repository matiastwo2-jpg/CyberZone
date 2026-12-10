package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;

/**
 * Estado de una sesion (C6): lista cerrada con un orden definido.
 * Toda sesion se registra en el primer estado (RESERVADA).
 */
public enum EstadoSesion {
    RESERVADA("Reservada"),
    EN_CURSO("En curso"),
    FINALIZADA("Finalizada"),
    PAGADA("Pagada");

    private final String texto;

    EstadoSesion(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /** Estado que sigue en el orden definido (el ultimo no tiene siguiente). */
    public EstadoSesion siguiente() {
        if (esUltimo()) {
            return this;
        }
        return values()[ordinal() + 1];
    }

    public boolean esUltimo() {
        return this == PAGADA;
    }

    /** Convierte el texto guardado en la base de datos al valor del enum. */
    public static EstadoSesion desdeTexto(String texto) throws DatoInvalidoException {
        for (EstadoSesion e : values()) {
            if (e.texto.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new DatoInvalidoException("Estado desconocido: " + texto
                + ". Use Reservada, En curso, Finalizada o Pagada.");
    }

    @Override
    public String toString() {
        return texto;
    }
}
