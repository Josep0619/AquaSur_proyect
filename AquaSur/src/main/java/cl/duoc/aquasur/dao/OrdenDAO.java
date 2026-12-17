package cl.duoc.aquasur.dao;
import cl.duoc.aquasur.modelo.Orden;
import java.sql.SQLException;
import java.util.List;
public interface OrdenDAO {
    List<Orden> listar() throws SQLException;
    void guardar(Orden orden) throws SQLException;
    void modificar(Orden orden) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    void entregar(String codigo) throws SQLException;
}
