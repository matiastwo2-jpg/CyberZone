package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import java.time.LocalDate;

/**
 * Sesion en un PC de oficina con servicio de impresion. No acumula puntos.
 */
public class SesionOficina extends Sesion {

    public static final int PRECIO_HORA = 800;
    public static final int PRECIO_PAGINA_BN = 50;
    public static final int PRECIO_PAGINA_COLOR = 200;
    public static final int MAX_PAGINAS_BN = 200;
    public static final int MAX_PAGINAS_COLOR = 100;

    private int paginasBN;
    private int paginasColor;

    public SesionOficina(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                         int paginasBN, int paginasColor) throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas);
        setPaginasBN(paginasBN);
        setPaginasColor(paginasColor);
    }

    public SesionOficina(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                         EstadoSesion estado, int paginasBN, int paginasColor) throws DatoInvalidoException {
        super(codigo, cliente, numeroPuesto, fecha, horas, estado);
        setPaginasBN(paginasBN);
        setPaginasColor(paginasColor);
    }

    /** $800 por hora + $50 por pagina B/N + $200 por pagina a color. */
    @Override
    public int calcularCosto() {
        return PRECIO_HORA * getHoras()
                + PRECIO_PAGINA_BN * paginasBN
                + PRECIO_PAGINA_COLOR * paginasColor;
    }

    @Override
    public String getTipo() {
        return "PC Oficina";
    }

    @Override
    public String getPrefijo() {
        return "OFI";
    }

    public int getPaginasBN() {
        return paginasBN;
    }

    public void setPaginasBN(int paginasBN) throws DatoInvalidoException {
        this.paginasBN = Validador.rango(paginasBN, 0, MAX_PAGINAS_BN, "paginas blanco y negro");
    }

    public int getPaginasColor() {
        return paginasColor;
    }

    public void setPaginasColor(int paginasColor) throws DatoInvalidoException {
        this.paginasColor = Validador.rango(paginasColor, 0, MAX_PAGINAS_COLOR, "paginas a color");
    }
}
