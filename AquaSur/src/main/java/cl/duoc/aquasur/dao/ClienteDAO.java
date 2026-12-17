package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Contrato de persistencia: el resto de la aplicación no necesita conocer SQL. */
public interface ClienteDAO {
    List<Cliente> listar() throws SQLException;
    Optional<Cliente> buscarPorRut(String rut) throws SQLException;
    void guardar(Cliente cliente) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(String rut) throws SQLException;
}
