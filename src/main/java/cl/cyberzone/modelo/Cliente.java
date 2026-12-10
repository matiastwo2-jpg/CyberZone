package cl.cyberzone.modelo;

import cl.cyberzone.excepciones.DatoInvalidoException;

/**
 * Entidad relacionada (C4). Un cliente puede tener varias sesiones.
 */
public class Cliente {

    private static final String FORMATO_RUT = "\\d{7,8}-[\\dkK]";
    private static final String FORMATO_TELEFONO = "\\d{9}";
    private static final String FORMATO_CORREO = "[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+";

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo)
            throws DatoInvalidoException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws DatoInvalidoException {
        String valor = Validador.obligatorio(rut, "RUT");
        if (!valor.matches(FORMATO_RUT)) {
            throw new DatoInvalidoException("El RUT debe tener el formato 12345678-9 (sin puntos, con guion).");
        }
        this.rut = valor.toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws DatoInvalidoException {
        this.nombreCompleto = Validador.obligatorio(nombreCompleto, "nombre completo");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws DatoInvalidoException {
        String valor = Validador.obligatorio(telefono, "telefono");
        if (!valor.matches(FORMATO_TELEFONO)) {
            throw new DatoInvalidoException("El telefono debe tener exactamente 9 digitos.");
        }
        this.telefono = valor;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws DatoInvalidoException {
        String valor = Validador.obligatorio(correo, "correo");
        if (!valor.matches(FORMATO_CORREO)) {
            throw new DatoInvalidoException("El correo debe tener un formato valido, por ejemplo nombre@correo.cl.");
        }
        this.correo = valor;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
