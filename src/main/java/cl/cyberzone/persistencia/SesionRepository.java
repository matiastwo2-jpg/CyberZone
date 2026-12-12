package cl.cyberzone.persistencia;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Acumulable;
import cl.cyberzone.modelo.Cliente;
import cl.cyberzone.modelo.EstadoSesion;
import cl.cyberzone.modelo.Sesion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository: centraliza todas las operaciones de gestion (IE 2.7.1 / 3.4.1).
 * - Trabaja solo con las INTERFACES SesionDAO y ClienteDAO (se inyectan por el constructor).
 * - Mantiene en memoria una coleccion con las sesiones y un mapa de clientes por RUT.
 * - El controlador de la vista SOLO debe hablar con esta clase.
 */
public class SesionRepository {

    private final SesionDAO sesionDAO;
    private final ClienteDAO clienteDAO;

    private final List<Sesion> sesiones = new ArrayList<>();
    private final Map<String, Cliente> clientes = new HashMap<>();

    public SesionRepository(SesionDAO sesionDAO, ClienteDAO clienteDAO) {
        this.sesionDAO = sesionDAO;
        this.clienteDAO = clienteDAO;
    }

    /** Lee clientes y sesiones desde la base de datos. Se llama al abrir la aplicacion. */
    public void cargarDatos() throws PersistenciaException {
        clientes.clear();
        for (Cliente c : clienteDAO.listar()) {
            clientes.put(c.getRut(), c);
        }
        sesiones.clear();
        for (Sesion s : sesionDAO.listar()) {
            // Se enlaza cada sesion al MISMO objeto Cliente del mapa (relacion 1 a muchos)
            try {
                s.setCliente(clientes.get(s.getCliente().getRut()));
            } catch (DatoInvalidoException e) {
                throw new PersistenciaException("La sesion " + s.getCodigo() + " no tiene cliente valido.", e);
            }
            sesiones.add(s);
        }
    }

    // ------------------------------- Sesiones -------------------------------

    /** Todas las sesiones (copia de solo lectura). */
    public List<Sesion> listarSesiones() {
        return Collections.unmodifiableList(sesiones);
    }

    /** RF1: registra una sesion nueva. El cliente ya debe estar registrado. */
    public void registrarSesion(Sesion sesion) throws DatoInvalidoException, PersistenciaException {
        if (buscarSesion(sesion.getCodigo()) != null) {
            throw new DatoInvalidoException("Ya existe una sesion con el codigo " + sesion.getCodigo() + ".");
        }
        if (sesion.getFecha().isBefore(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de la sesion no puede ser anterior a hoy.");
        }
        if (!clientes.containsKey(sesion.getCliente().getRut())) {
            throw new DatoInvalidoException("El cliente " + sesion.getCliente().getRut()
                    + " no esta registrado. Registrelo primero.");
        }
        sesionDAO.insertar(sesion);   // primero la BD; si falla, la coleccion no cambia
        sesiones.add(sesion);
    }

    /** RF4: guarda los cambios de una sesion existente (el codigo no cambia). */
    public void actualizarSesion(Sesion sesion) throws DatoInvalidoException, PersistenciaException {
        int posicion = posicionDe(sesion.getCodigo());
        if (posicion == -1) {
            throw new DatoInvalidoException("No existe la sesion " + sesion.getCodigo() + ".");
        }
        sesionDAO.actualizar(sesion);
        sesiones.set(posicion, sesion);
    }

    /** RF5: elimina una sesion (la confirmacion al usuario la pide el controlador). */
    public void eliminarSesion(String codigo) throws DatoInvalidoException, PersistenciaException {
        if (buscarSesion(codigo) == null) {
            throw new DatoInvalidoException("No existe la sesion " + codigo + ".");
        }
        sesionDAO.eliminar(codigo);
        sesiones.removeIf(s -> s.getCodigo().equalsIgnoreCase(codigo));
    }

    /** Avanza la sesion al siguiente estado y lo guarda en la base de datos. */
    public void avanzarEstado(Sesion sesion) throws DatoInvalidoException, PersistenciaException {
        EstadoSesion estadoAnterior = sesion.getEstado();
        sesion.avanzarEstado();
        try {
            sesionDAO.actualizar(sesion);
        } catch (PersistenciaException e) {
            sesion.setEstado(estadoAnterior);
            throw e;
        }
    }

    public Sesion buscarSesion(String codigo) {
        for (Sesion s : sesiones) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }

    /** RF3: busca por codigo, RUT o nombre del cliente (texto vacio = todas). */
    public List<Sesion> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarSesiones();
        }
        String t = texto.trim().toLowerCase();
        List<Sesion> resultado = new ArrayList<>();
        for (Sesion s : sesiones) {
            if (s.getCodigo().toLowerCase().contains(t)
                    || s.getCliente().getRut().toLowerCase().contains(t)
                    || s.getCliente().getNombreCompleto().toLowerCase().contains(t)) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    /** Propone el siguiente codigo libre para un tipo. Ej: si existe GAM-0003, devuelve GAM-0004. */
    public String siguienteCodigo(String prefijo) {
        int mayor = 0;
        for (Sesion s : sesiones) {
            if (s.getCodigo().startsWith(prefijo + "-")) {
                mayor = Math.max(mayor, Integer.parseInt(s.getCodigo().substring(4)));
            }
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    /** Suma del costo de todas las sesiones (polimorfismo: cada una calcula a su manera). */
    public int totalCostos() {
        int total = 0;
        for (Sesion s : sesiones) {
            total += s.calcularCosto();
        }
        return total;
    }

    /** Puntos de fidelidad de un cliente: solo suman las sesiones que implementan Acumulable. */
    public int puntosDeCliente(String rut) {
        int puntos = 0;
        for (Sesion s : sesiones) {
            if (s.getCliente().getRut().equalsIgnoreCase(rut) && s instanceof Acumulable a) {
                puntos += a.calcularPuntos();
            }
        }
        return puntos;
    }

    /** Cantidad de sesiones asociadas a un cliente (sirve para la variante R2/R4). */
    public int contarSesionesDeCliente(String rut) {
        int cantidad = 0;
        for (Sesion s : sesiones) {
            if (s.getCliente().getRut().equalsIgnoreCase(rut)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private int posicionDe(String codigo) {
        for (int i = 0; i < sesiones.size(); i++) {
            if (sesiones.get(i).getCodigo().equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------- Clientes -------------------------------

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes.values());
    }

    public Cliente buscarCliente(String rut) {
        return rut == null ? null : clientes.get(rut.trim().toUpperCase());
    }

    /** RF1: permite registrar el cliente en el mismo momento en que se registra la sesion. */
    public void registrarCliente(Cliente cliente) throws DatoInvalidoException, PersistenciaException {
        if (clientes.containsKey(cliente.getRut())) {
            throw new DatoInvalidoException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.put(cliente.getRut(), cliente);
    }
}
