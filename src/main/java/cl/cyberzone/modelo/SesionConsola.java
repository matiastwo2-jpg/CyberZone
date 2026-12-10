package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.util.List;

/**
 * Sesion en una estacion de consola. Acumula puntos de fidelidad.
 */
public class SesionConsola extends Sesion implements Acumulable {

    public static final List<String> CONSOLAS = List.of("PlayStation 5", "Xbox Series X", "Nintendo Switch");
    public static final int PRECIO_HORA = 2000;
    public static final int PRECIO_CONTROL_EXTRA_HORA = 500;
    public static final int MIN_CONTROLES = 1;
    public static final int MAX_CONTROLES = 4;
    public static final int PUNTOS_HORA = 8;

    private String tipoConsola;
    private int controles;

    public SesionConsola(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                         String tipoConsola, int controles) throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas);
        setTipoConsola(tipoConsola);
        setControles(controles);
    }

    public SesionConsola(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                         EstadoSesion estado, String tipoConsola, int controles) throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas, estado);
        setTipoConsola(tipoConsola);
        setControles(controles);
    }

    /** $2.000 por hora + $500 por hora por cada control adicional al primero. */
    @Override
    public int calcularCosto() {
        int controlesExtra = controles - 1;
        return PRECIO_HORA * getHoras() + PRECIO_CONTROL_EXTRA_HORA * getHoras() * controlesExtra;
    }

    /** 8 puntos por hora contratada. */
    @Override
    public int calcularPuntos() {
        return PUNTOS_HORA * getHoras();
    }

    @Override
    public String getTipo() {
        return "Consola";
    }

    @Override
    public String getPrefijo() {
        return "CON";
    }

    public String getTipoConsola() {
        return tipoConsola;
    }

    public void setTipoConsola(String tipoConsola) throws DatoInvalidoException {
        this.tipoConsola = Validador.opcion(tipoConsola, CONSOLAS, "tipo de consola");
    }

    public int getControles() {
        return controles;
    }

    public void setControles(int controles) throws DatoInvalidoException {
        this.controles = Validador.rango(controles, MIN_CONTROLES, MAX_CONTROLES, "cantidad de controles");
    }
}
