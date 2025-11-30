package Adapters;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Probando conexión a Postgres...");
        try (Connection c = PostgresConnectionProvider.getConnection("jdbc:postgresql://localhost:5433/DesarrolloU4", "postgres", "123456")) {
            System.out.println("Conexión establecida OK: " + (c != null && !c.isClosed()));
        } catch (Exception e) {
            System.err.println("Error al conectar: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(2);
        }
        System.out.println("Prueba finalizada.");
    }
}
