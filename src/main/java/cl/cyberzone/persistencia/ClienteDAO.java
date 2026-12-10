package cl.cyberzone.persistencia;

import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Cliente;
import java.util.List;

/**
 * Contrato de acceso a datos de los clientes.
 */
public interface ClienteDAO {

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    List<Cliente> listar() throws PersistenciaException;
}
