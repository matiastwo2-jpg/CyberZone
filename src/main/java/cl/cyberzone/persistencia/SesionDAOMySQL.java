package cl.cyberzone.persistencia;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Cliente;
import cl.cyberzone.modelo.EstadoSesion;
import cl.cyberzone.modelo.Sesion;
import cl.cyberzone.modelo.SesionConsola;
import cl.cyberzone.modelo.SesionGamer;
import cl.cyberzone.modelo.SesionOficina;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion concreta de SesionDAO con MySQL.
 * Cada sesion se guarda en la tabla "sesion" (datos comunes) y en la tabla de su tipo
 * (sesion_gamer, sesion_oficina o sesion_consola). Ambas escrituras van en una transaccion.
 */
public class SesionDAOMySQL implements SesionDAO {

    private static final String SQL_INSERTAR_SESION =
            "INSERT INTO sesion (codigo, rut_cliente, tipo, numero_puesto, fecha, horas, estado) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    // En las tablas de cada tipo el codigo va como 3er parametro (igual que en los UPDATE)
    private static final String SQL_INSERTAR_GAMER =
            "INSERT INTO sesion_gamer (calidad_grafica, audifonos, codigo) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_OFICINA =
            "INSERT INTO sesion_oficina (paginas_bn, paginas_color, codigo) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_CONSOLA =
            "INSERT INTO sesion_consola (tipo_consola, controles, codigo) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_SESION =
            "UPDATE sesion SET rut_cliente = ?, numero_puesto = ?, fecha = ?, horas = ?, estado = ? "
            + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_GAMER =
            "UPDATE sesion_gamer SET calidad_grafica = ?, audifonos = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_OFICINA =
            "UPDATE sesion_oficina SET paginas_bn = ?, paginas_color = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_CONSOLA =
            "UPDATE sesion_consola SET tipo_consola = ?, controles = ? WHERE codigo = ?";

    // ON DELETE CASCADE borra tambien la fila de la tabla del tipo
    private static final String SQL_ELIMINAR = "DELETE FROM sesion WHERE codigo = ?";

    private static final String SQL_SELECT_BASE =
            "SELECT s.codigo, s.tipo, s.numero_puesto, s.fecha, s.horas, s.estado, "
            + "c.rut, c.nombre_completo, c.telefono, c.correo, "
            + "g.calidad_grafica, g.audifonos, o.paginas_bn, o.paginas_color, k.tipo_consola, k.controles "
            + "FROM sesion s "
            + "JOIN cliente c ON c.rut = s.rut_cliente "
            + "LEFT JOIN sesion_gamer g ON g.codigo = s.codigo "
            + "LEFT JOIN sesion_oficina o ON o.codigo = s.codigo "
            + "LEFT JOIN sesion_consola k ON k.codigo = s.codigo ";
    private static final String SQL_BUSCAR = SQL_SELECT_BASE + "WHERE s.codigo = ?";
    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY s.codigo";

    @Override
    public void insertar(Sesion sesion) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_SESION)) {
                ps.setString(1, sesion.getCodigo());
                ps.setString(2, sesion.getCliente().getRut());
                ps.setString(3, tipoBD(sesion));
                ps.setInt(4, sesion.getNumeroPuesto());
                ps.setDate(5, Date.valueOf(sesion.getFecha()));
                ps.setInt(6, sesion.getHoras());
                ps.setString(7, sesion.getEstado().getTexto());
                verificarFilas(ps.executeUpdate(), sesion.getCodigo());
            }
            try (PreparedStatement ps = con.prepareStatement(sqlInsertarTipo(sesion))) {
                asignarDatosTipo(ps, sesion);
                ps.setString(3, sesion.getCodigo());
                verificarFilas(ps.executeUpdate(), sesion.getCodigo());
            }
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("Error al registrar la sesion: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            deshacer(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizar(Sesion sesion) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_SESION)) {
                ps.setString(1, sesion.getCliente().getRut());
                ps.setInt(2, sesion.getNumeroPuesto());
                ps.setDate(3, Date.valueOf(sesion.getFecha()));
                ps.setInt(4, sesion.getHoras());
                ps.setString(5, sesion.getEstado().getTexto());
                ps.setString(6, sesion.getCodigo());
                verificarFilas(ps.executeUpdate(), sesion.getCodigo());
            }
            try (PreparedStatement ps = con.prepareStatement(sqlActualizarTipo(sesion))) {
                asignarDatosTipo(ps, sesion);
                ps.setString(3, sesion.getCodigo());
                verificarFilas(ps.executeUpdate(), sesion.getCodigo());
            }
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("Error al actualizar la sesion: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            deshacer(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate(), codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la sesion: " + e.getMessage(), e);
        }
    }

    @Override
    public Sesion buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la sesion: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Sesion> listar() throws PersistenciaException {
        List<Sesion> sesiones = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sesiones.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las sesiones: " + e.getMessage(), e);
        }
        return sesiones;
    }

    // ----------------------------- Metodos auxiliares -----------------------------

    /** Convierte una fila del SELECT en el objeto del subtipo que corresponde. */
    private Sesion mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                    rs.getString("telefono"), rs.getString("correo"));
            String codigo = rs.getString("codigo");
            int puesto = rs.getInt("numero_puesto");
            java.time.LocalDate fecha = rs.getDate("fecha").toLocalDate();
            int horas = rs.getInt("horas");
            EstadoSesion estado = EstadoSesion.desdeTexto(rs.getString("estado"));

            switch (rs.getString("tipo")) {
                case "GAMER":
                    return new SesionGamer(codigo, cliente, puesto, fecha, horas, estado,
                            rs.getString("calidad_grafica"), rs.getBoolean("audifonos"));
                case "OFICINA":
                    return new SesionOficina(codigo, cliente, puesto, fecha, horas, estado,
                            rs.getInt("paginas_bn"), rs.getInt("paginas_color"));
                case "CONSOLA":
                    return new SesionConsola(codigo, cliente, puesto, fecha, horas, estado,
                            rs.getString("tipo_consola"), rs.getInt("controles"));
                default:
                    throw new PersistenciaException("Tipo de sesion desconocido: " + rs.getString("tipo"));
            }
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Dato invalido en la base de datos: " + e.getMessage(), e);
        }
    }

    /** Valor de la columna "tipo" segun la subclase. */
    private String tipoBD(Sesion sesion) {
        if (sesion instanceof SesionGamer) {
            return "GAMER";
        } else if (sesion instanceof SesionOficina) {
            return "OFICINA";
        }
        return "CONSOLA";
    }

    private String sqlInsertarTipo(Sesion sesion) {
        if (sesion instanceof SesionGamer) {
            return SQL_INSERTAR_GAMER;
        } else if (sesion instanceof SesionOficina) {
            return SQL_INSERTAR_OFICINA;
        }
        return SQL_INSERTAR_CONSOLA;
    }

    private String sqlActualizarTipo(Sesion sesion) {
        if (sesion instanceof SesionGamer) {
            return SQL_ACTUALIZAR_GAMER;
        } else if (sesion instanceof SesionOficina) {
            return SQL_ACTUALIZAR_OFICINA;
        }
        return SQL_ACTUALIZAR_CONSOLA;
    }

    /** Asigna los parametros 1 y 2 con los datos propios del tipo (el 3 es siempre el codigo). */
    private void asignarDatosTipo(PreparedStatement ps, Sesion sesion) throws SQLException {
        if (sesion instanceof SesionGamer g) {
            ps.setString(1, g.getCalidadGrafica());
            ps.setBoolean(2, g.isAudifonos());
        } else if (sesion instanceof SesionOficina o) {
            ps.setInt(1, o.getPaginasBN());
            ps.setInt(2, o.getPaginasColor());
        } else if (sesion instanceof SesionConsola k) {
            ps.setString(1, k.getTipoConsola());
            ps.setInt(2, k.getControles());
        }
    }

    /** Verifica que la sentencia de escritura haya afectado al menos una fila. */
    private void verificarFilas(int filas, String codigo) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("No se encontro la sesion " + codigo + " en la base de datos.");
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transaccion: " + e.getMessage());
            }
        }
    }
}
