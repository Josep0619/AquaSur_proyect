package cl.duoc.aquasur.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre una conexión nueva para cada operación; quien la recibe debe cerrarla. */
public final class Conexion {
    private Conexion() { }

    public static Connection abrir() throws SQLException {
        String url = System.getenv().getOrDefault("AQUASUR_DB_URL", "jdbc:mysql://localhost:3306/aquasur?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Santiago");
        String usuario = System.getenv().getOrDefault("AQUASUR_DB_USUARIO", "root");
        String clave = System.getenv().getOrDefault("AQUASUR_DB_CLAVE", "");
        return DriverManager.getConnection(url, usuario, clave);
    }
}
