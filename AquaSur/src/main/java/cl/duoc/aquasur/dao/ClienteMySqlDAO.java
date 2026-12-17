package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.Conexion;
import cl.duoc.aquasur.modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ClienteMySqlDAO implements ClienteDAO {
    @Override public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut,nombres,apellidos,telefono,correo FROM cliente ORDER BY apellidos,nombres";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) clientes.add(leer(r));
        }
        return clientes;
    }
    @Override public Optional<Cliente> buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut,nombres,apellidos,telefono,correo FROM cliente WHERE rut=?";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, rut);
            try (ResultSet r = p.executeQuery()) { return r.next() ? Optional.of(leer(r)) : Optional.empty(); }
        }
    }
    // PreparedStatement envía los valores por separado de la sentencia SQL.
    @Override public void guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut,nombres,apellidos,telefono,correo) VALUES (?,?,?,?,?)";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, cliente.getRut()); p.setString(2, cliente.getNombres());
            p.setString(3, cliente.getApellidos()); p.setString(4, cliente.getTelefono()); p.setString(5, cliente.getCorreo());
            p.executeUpdate();
        }
    }
    @Override public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombres=?,apellidos=?,telefono=?,correo=? WHERE rut=?";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, cliente.getNombres()); p.setString(2, cliente.getApellidos());
            p.setString(3, cliente.getTelefono()); p.setString(4, cliente.getCorreo()); p.setString(5, cliente.getRut());
            return p.executeUpdate() > 0;
        }
    }
    @Override public boolean eliminar(String rut) throws SQLException {
        // La clave foránea impide eliminar clientes con órdenes, incluso ante accesos concurrentes.
        String sql = "DELETE FROM cliente WHERE rut=?";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, rut); return p.executeUpdate() > 0;
        }
    }
    private Cliente leer(ResultSet r) throws SQLException {
        return new Cliente(r.getString("rut"), r.getString("nombres"), r.getString("apellidos"), r.getString("telefono"), r.getString("correo"));
    }
}
