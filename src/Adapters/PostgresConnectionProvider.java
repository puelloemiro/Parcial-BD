package Adapters;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Proveedor de conexiones a PostgreSQL.
 *
 * Lectura de configuración por este orden:
 * 1) Variable de entorno PG_URL (jdbc:postgresql://host:port/db)
 * 2) Variables de entorno PG_HOST, PG_PORT, PG_DB, PG_USER, PG_PASSWORD
 * 3) Propiedades del sistema Java (-DPG_URL=... o -DPG_HOST=...)
 * Si no se encuentran, lanza RuntimeException con instrucción para el usuario.
 */
public class PostgresConnectionProvider {

    /**
     * Obtiene una conexión leyendo variables de entorno o propiedades del sistema.
     */
    public static Connection getConnection() throws SQLException {
        // 1) intentar variables de entorno
        String pgUrl = System.getenv("PG_URL");
        if (pgUrl != null && !pgUrl.isBlank()) {
            Properties props = new Properties();
            String user = System.getenv("PG_USER");
            String pass = System.getenv("PG_PASSWORD");
            if (user != null) props.setProperty("user", user);
            if (pass != null) props.setProperty("password", pass);
            return DriverManager.getConnection(pgUrl, props);
        }

        // 2) intentar propiedades del sistema Java (permitir -DPG_URL=...)
        String pgUrlProp = System.getProperty("PG_URL");
        if (pgUrlProp != null && !pgUrlProp.isBlank()) {
            Properties props = new Properties();
            String user = System.getProperty("PG_USER");
            String pass = System.getProperty("PG_PASSWORD");
            if (user != null) props.setProperty("user", user);
            if (pass != null) props.setProperty("password", pass);
            return DriverManager.getConnection(pgUrlProp, props);
        }

        // 3) intentar variables de entorno separadas (host/port/db)
        String host = System.getenv("PG_HOST");
        String port = System.getenv("PG_PORT");
        String db = System.getenv("PG_DB");
        String user = System.getenv("PG_USER");
        String pass = System.getenv("PG_PASSWORD");

        if (host != null && db != null) {
            if (port == null || port.isBlank()) port = "5432";
            String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, db);
            Properties props = new Properties();
            if (user != null) props.setProperty("user", user);
            if (pass != null) props.setProperty("password", pass);
            return DriverManager.getConnection(url, props);
        }

        // 4) intentar propiedades del sistema separadas (-DPG_HOST...)
        String hostProp = System.getProperty("PG_HOST");
        String portProp = System.getProperty("PG_PORT");
        String dbProp = System.getProperty("PG_DB");
        String userProp = System.getProperty("PG_USER");
        String passProp = System.getProperty("PG_PASSWORD");
        if (hostProp != null && dbProp != null) {
            if (portProp == null || portProp.isBlank()) portProp = "5432";
            String url = String.format("jdbc:postgresql://%s:%s/%s", hostProp, portProp, dbProp);
            Properties props = new Properties();
            if (userProp != null) props.setProperty("user", userProp);
            if (passProp != null) props.setProperty("password", passProp);
            return DriverManager.getConnection(url, props);
        }

        throw new RuntimeException("No se encontró configuración de Postgres. Configure PG_URL o PG_HOST/PG_DB y PG_USER/PG_PASSWORD como variables de entorno o propiedades de sistema. Ejemplo: java -DPG_URL=jdbc:postgresql://localhost:5433/DesarrolloU4 -DPG_USER=postgres -DPG_PASSWORD=123456 -cp ...");
    }

    /**
     * Conveniencia: obtener conexión directamente con parámetros (útil para pruebas locales).
     */
    public static Connection getConnection(String url, String user, String password) throws SQLException {
        Properties props = new Properties();
        if (user != null) props.setProperty("user", user);
        if (password != null) props.setProperty("password", password);
        return DriverManager.getConnection(url, props);
    }
}
