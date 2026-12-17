package cl.duoc.aquasur.repository;
import cl.duoc.aquasur.dao.OrdenDAO;
import cl.duoc.aquasur.modelo.Orden;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
public final class OrdenRepository {
    private final OrdenDAO dao;
    public OrdenRepository(OrdenDAO dao) { this.dao=Objects.requireNonNull(dao); }
    public List<Orden> listar() throws SQLException { return dao.listar(); }
    public void guardar(Orden orden) throws SQLException { dao.guardar(orden); }
    public void modificar(Orden orden) throws SQLException { dao.modificar(orden); }
    public void eliminar(String codigo) throws SQLException { dao.eliminar(codigo); }
    public void entregar(String codigo) throws SQLException { dao.entregar(codigo); }
}
