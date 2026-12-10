package cl.cyberzone.persistencia;

import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Sesion;
import java.util.List;

/**
 * Contrato de acceso a datos de las sesiones (patron DAO).
 * El Repository solo conoce esta interfaz, no la implementacion MySQL.
 */
public interface SesionDAO {

    void insertar(Sesion sesion) throws PersistenciaException;

    void actualizar(Sesion sesion) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    Sesion buscarPorCodigo(String codigo) throws PersistenciaException;

    List<Sesion> listar() throws PersistenciaException;
}
