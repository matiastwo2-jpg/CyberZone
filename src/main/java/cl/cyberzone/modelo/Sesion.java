package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import java.time.LocalDate;

/**
 * Elemento principal del negocio (C1): una sesion de uso de un puesto del ciber.
 * Es abstracta porque no existe una "sesion" generica: siempre es Gamer, Oficina o Consola.
 */
public abstract class Sesion {

    public static final int PUESTO_MIN = 1;
    public static final int PUESTO_MAX = 30;
    public static final int HORAS_MIN = 1;
    public static final int HORAS_MAX = 12;

    private final String codigo;      // C5: no se puede modificar una vez creado (final, sin setter)
    private Cliente cliente;          // C4: colaboracion entre objetos
    private int numeroPuesto;
    private LocalDate fecha;
    private int horas;
    private EstadoSesion estado;

    /** Constructor para registrar una sesion nueva: parte en el primer estado. */
    protected Sesion(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas)
            throws DatoInvalidoException {
        this(codigo, cliente, numeroPuesto, fecha, horas, EstadoSesion.RESERVADA);
    }

    /** Constructor completo, usado al cargar desde la base de datos. */
    protected Sesion(String codigo, Cliente cliente, int numeroPuesto, LocalDate fecha, int horas,
                     EstadoSesion estado) throws DatoInvalidoException {
        this.codigo = validarCodigo(codigo);
        setCliente(cliente);
        setNumeroPuesto(numeroPuesto);
        setFecha(fecha);
        setHoras(horas);
        setEstado(estado);
    }

    // ----------------------- Metodos abstractos (polimorfismo, C2) -----------------------

    /** Cada tipo calcula su costo con su propia regla. */
    public abstract int calcularCosto();

    /** Nombre del tipo para mostrar en la tabla. */
    public abstract String getTipo();

    /** Prefijo del codigo segun el tipo: GAM, OFI o CON. */
    public abstract String getPrefijo();

    // ----------------------- Sobrecarga -----------------------

    /** Sobrecarga de calcularCosto: aplica un porcentaje de descuento (0 a 100). */
    public int calcularCosto(int porcentajeDescuento) throws DatoInvalidoException {
        Validador.rango(porcentajeDescuento, 0, 100, "descuento");
        return calcularCosto() * (100 - porcentajeDescuento) / 100;
    }

    // ----------------------- Reglas -----------------------

    /** C5: tres letras del tipo, guion y cuatro digitos. Ej: GAM-0012. */
    private String validarCodigo(String codigo) throws DatoInvalidoException {
        String valor = Validador.obligatorio(codigo, "codigo").toUpperCase();
        if (!valor.matches(getPrefijo() + "-\\d{4}")) {
            throw new DatoInvalidoException("El codigo de una sesion " + getTipo() + " debe tener el formato "
                    + getPrefijo() + "-0000 (" + getPrefijo() + ", guion y 4 digitos).");
        }
        return valor;
    }

    /** Avanza al siguiente estado en el orden definido. */
    public void avanzarEstado() throws DatoInvalidoException {
        if (estado.esUltimo()) {
            throw new DatoInvalidoException("La sesion ya esta en el ultimo estado (" + estado + ").");
        }
        estado = estado.siguiente();
    }

    // ----------------------- Getters y setters -----------------------

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws DatoInvalidoException {
        if (cliente == null) {
            throw new DatoInvalidoException("Debe seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    public int getNumeroPuesto() {
        return numeroPuesto;
    }

    public void setNumeroPuesto(int numeroPuesto) throws DatoInvalidoException {
        this.numeroPuesto = Validador.rango(numeroPuesto, PUESTO_MIN, PUESTO_MAX, "numero de puesto");
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) throws DatoInvalidoException {
        if (fecha == null) {
            throw new DatoInvalidoException("El campo fecha es obligatorio.");
        }
        this.fecha = fecha;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) throws DatoInvalidoException {
        this.horas = Validador.rango(horas, HORAS_MIN, HORAS_MAX, "horas contratadas");
    }

    public EstadoSesion getEstado() {
        return estado;
    }

    public void setEstado(EstadoSesion estado) throws DatoInvalidoException {
        if (estado == null) {
            throw new DatoInvalidoException("El campo estado es obligatorio.");
        }
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " | " + getTipo() + " | " + cliente.getNombreCompleto() + " | " + estado
                + " | $" + calcularCosto();
    }
}
