package cl.cyberzone.persistencia;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion concreta de ClienteDAO con MySQL. Usa solo sentencias parametrizadas.
 */
public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No existe el cliente " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    /** Convierte una fila de la tabla cliente en un objeto Cliente. */
    private Cliente mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                    rs.getString("telefono"), rs.getString("correo"));
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Dato invalido en la base de datos: " + e.getMessage(), e);
        }
    }
}
