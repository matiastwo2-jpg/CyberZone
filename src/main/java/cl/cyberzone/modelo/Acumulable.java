package cl.cyberzone.modelo;

/**
 * Comportamiento comun (C3): programa de puntos de fidelidad.
 * Lo implementan las sesiones de entretenimiento (PC Gamer y Consola).
 */
public interface Acumulable {

    /** Puntos de fidelidad que gana el cliente con esta sesion. */
    int calcularPuntos();
}
