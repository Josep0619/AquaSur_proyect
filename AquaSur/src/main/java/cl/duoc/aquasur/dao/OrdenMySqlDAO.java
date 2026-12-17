package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.Conexion;
import cl.duoc.aquasur.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class OrdenMySqlDAO implements OrdenDAO {
    @Override public List<Orden> listar() throws SQLException {
        String sql = "SELECT o.*,c.nombres,c.apellidos,c.telefono,c.correo,p.kilos,s.categoria,s.cantidad FROM orden_servicio o JOIN cliente c ON c.rut=o.cliente_rut LEFT JOIN lavado_peso p ON p.codigo_orden=o.codigo LEFT JOIN lavado_seco s ON s.codigo_orden=o.codigo ORDER BY o.fecha_ingreso DESC,o.codigo";
        List<Orden> ordenes = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Cliente cliente = new Cliente(r.getString("cliente_rut"), r.getString("nombres"), r.getString("apellidos"), r.getString("telefono"), r.getString("correo"));
                Servicio servicio = switch (r.getString("tipo")) {
                    case "PESO" -> new LavadoPeso(r.getBigDecimal("kilos"));
                    case "SECO" -> new LavadoSeco(Categoria.valueOf(r.getString("categoria")), r.getInt("cantidad"));
                    default -> throw new SQLException("Tipo de servicio desconocido");
                };
                ordenes.add(new Orden(r.getString("codigo"), r.getDate("fecha_ingreso").toLocalDate(), cliente, servicio, Modalidad.valueOf(r.getString("modalidad")), Estado.valueOf(r.getString("estado"))));
            }
        }
        return ordenes;
    }
    @Override public void guardar(Orden orden) throws SQLException {
        if (orden.getEstado() != Estado.PENDIENTE) throw new IllegalArgumentException("La orden nueva debe estar pendiente");
        // Orden y detalle deben guardarse juntos: la transacción evita datos a medias.
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("INSERT INTO orden_servicio(codigo,cliente_rut,fecha_ingreso,tipo,modalidad,estado) VALUES(?,?,?,?,?,?)")) {
                    p.setString(1, orden.getCodigo()); p.setString(2, orden.getCliente().getRut()); p.setDate(3, Date.valueOf(orden.getFechaIngreso()));
                    p.setString(4, orden.getServicio() instanceof LavadoPeso ? "PESO" : "SECO"); p.setString(5, orden.getModalidad().name()); p.setString(6, orden.getEstado().name()); p.executeUpdate();
                }
                guardarDetalle(c, orden, false);
                // Confirma la transacción únicamente si ambas escrituras tuvieron éxito.
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
    @Override public void modificar(Orden orden) throws SQLException {
        orden.verificarPendiente();
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                String tipo;
                try (PreparedStatement p = c.prepareStatement("SELECT estado,tipo FROM orden_servicio WHERE codigo=? FOR UPDATE")) {
                    p.setString(1, orden.getCodigo());
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("La orden ya no existe");
                        if (!"PENDIENTE".equals(r.getString("estado"))) throw new IllegalStateException("La orden ya fue entregada");
                        tipo = r.getString("tipo");
                    }
                }
                if (!(tipo.equals(orden.getServicio() instanceof LavadoPeso ? "PESO" : "SECO"))) throw new IllegalArgumentException("El tipo de servicio no se puede cambiar");
                try (PreparedStatement p = c.prepareStatement("UPDATE orden_servicio SET cliente_rut=?,modalidad=? WHERE codigo=?")) {
                    p.setString(1, orden.getCliente().getRut()); p.setString(2, orden.getModalidad().name()); p.setString(3, orden.getCodigo()); p.executeUpdate();
                }
                guardarDetalle(c, orden, true); c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
    private void guardarDetalle(Connection c, Orden o, boolean actualizar) throws SQLException {
        if (o.getServicio() instanceof LavadoPeso s) {
            String sql = actualizar ? "UPDATE lavado_peso SET kilos=? WHERE codigo_orden=?" : "INSERT INTO lavado_peso(kilos,codigo_orden) VALUES(?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) { p.setBigDecimal(1,s.getKilos()); p.setString(2,o.getCodigo()); if (p.executeUpdate() != 1) throw new SQLException("Detalle de peso no encontrado"); }
        } else if (o.getServicio() instanceof LavadoSeco s) {
            String sql = actualizar ? "UPDATE lavado_seco SET categoria=?,cantidad=? WHERE codigo_orden=?" : "INSERT INTO lavado_seco(categoria,cantidad,codigo_orden) VALUES(?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) { p.setString(1,s.getCategoria().name()); p.setInt(2,s.getCantidad()); p.setString(3,o.getCodigo()); if (p.executeUpdate() != 1) throw new SQLException("Detalle de lavado en seco no encontrado"); }
        } else throw new IllegalArgumentException("Servicio no reconocido");
    }
    @Override public void eliminar(String codigo) throws SQLException { cambiar("DELETE FROM orden_servicio WHERE codigo=? AND estado='PENDIENTE'", codigo); }
    @Override public void entregar(String codigo) throws SQLException { cambiar("UPDATE orden_servicio SET estado='ENTREGADA' WHERE codigo=? AND estado='PENDIENTE'", codigo); }
    // La condición SQL también protege contra cambios sobre una orden entregada.
    private void cambiar(String sql, String codigo) throws SQLException {
        try (Connection c=Conexion.abrir(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,codigo); if (p.executeUpdate()!=1) throw new IllegalStateException("La orden no existe o ya fue entregada");
        }
    }
}
