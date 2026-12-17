package cl.duoc.aquasur.repository;

import cl.duoc.aquasur.dao.ClienteDAO;
import cl.duoc.aquasur.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Punto de acceso para los controladores; permite sustituir el DAO. */
public final class ClienteRepository {
    private final ClienteDAO dao;
    public ClienteRepository(ClienteDAO dao) { this.dao = Objects.requireNonNull(dao); }
    public List<Cliente> listar() throws SQLException { return dao.listar(); }
    public Optional<Cliente> buscarPorRut(String rut) throws SQLException { return dao.buscarPorRut(rut); }
    public void guardar(Cliente cliente) throws SQLException { dao.guardar(cliente); }
    public boolean actualizar(Cliente cliente) throws SQLException { return dao.actualizar(cliente); }
    public boolean eliminar(String rut) throws SQLException { return dao.eliminar(rut); }
}
