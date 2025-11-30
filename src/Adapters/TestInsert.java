package Adapters;

import Infraestructure.ArticuloRepositoryPostgres;
import Domain.Articulo;

import java.sql.Connection;
import java.util.List;

public class TestInsert {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5433/DesarrolloU4";
        String user = "postgres";
        String pass = "123456";
        try (Connection c = PostgresConnectionProvider.getConnection(url, user, pass)) {
            ArticuloRepositoryPostgres repo = new ArticuloRepositoryPostgres(c);
            // crear un artículo de prueba con id único (timestamp)
            int id = (int)(System.currentTimeMillis() / 1000 % Integer.MAX_VALUE);
            Articulo a = new Articulo(id, "Prueba desde TestInsert", "Resumen prueba", "Revista Test", 2025);
            repo.crear(a);
            System.out.println("Artículo insertado con id=" + id);
            List<Articulo> list = repo.listar();
            System.out.println("Total registros en DB: " + list.size());
            list.stream().limit(5).forEach(x -> System.out.println(x));
        } catch (Exception e) {
            System.err.println("Error en TestInsert: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

