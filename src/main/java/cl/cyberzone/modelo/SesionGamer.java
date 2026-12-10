package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.util.List;

/**
 * Sesion en un PC Gamer. Acumula puntos de fidelidad.
 */
public class SesionGamer extends Sesion implements Acumulable {

    public static final List<String> CALIDADES = List.of("Media", "Alta", "Ultra");
    public static final int PRECIO_HORA = 1500;
    public static final int RECARGO_ULTRA_HORA = 400;
    public static final int PRECIO_AUDIFONOS = 1000;
    public static final int PUNTOS_HORA = 10;

    private String calidadGrafica;
    private boolean audifonos;

    /** Registrar una sesion nueva (estado Reservada). */
    public SesionGamer(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                       String calidadGrafica, boolean audifonos) throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas);
        setCalidadGrafica(calidadGrafica);
        setAudifonos(audifonos);
    }

    /** Cargar desde la base de datos (con su estado guardado). */
    public SesionGamer(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                       EstadoSesion estado, String calidadGrafica, boolean audifonos)
            throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas, estado);
        setCalidadGrafica(calidadGrafica);
        setAudifonos(audifonos);
    }

    /** $1.500 por hora, +$400 por hora si es Ultra, +$1.000 si arrienda audifonos. */
    @Override
    public int calcularCosto() {
        int costo = PRECIO_HORA * getHoras();
        if (calidadGrafica.equals("Ultra")) {
            costo += RECARGO_ULTRA_HORA * getHoras();
        }
        if (audifonos) {
            costo += PRECIO_AUDIFONOS;
        }
        return costo;
    }

    /** 10 puntos por hora contratada. */
    @Override
    public int calcularPuntos() {
        return PUNTOS_HORA * getHoras();
    }

    @Override
    public String getTipo() {
        return "PC Gamer";
    }

    @Override
    public String getPrefijo() {
        return "GAM";
    }

    public String getCalidadGrafica() {
        return calidadGrafica;
    }

    public void setCalidadGrafica(String calidadGrafica) throws DatoInvalidoException {
        this.calidadGrafica = Validador.opcion(calidadGrafica, CALIDADES, "calidad grafica");
    }

    public boolean isAudifonos() {
        return audifonos;
    }

    public void setAudifonos(boolean audifonos) {
        this.audifonos = audifonos;
    }
}
