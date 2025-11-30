/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Infraestructure;

import Domain.Articulo;
import Domain.ArticuloRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArticuloRepositoryPostgres implements ArticuloRepository {

    private final Connection conn;

    public ArticuloRepositoryPostgres(Connection conn) {
        this.conn = conn;
        System.out.println("ArticuloRepositoryPostgres: conexión recibida: " + (conn != null));
        try {
            System.out.println("ArticuloRepositoryPostgres: autoCommit=" + conn.getAutoCommit());
        } catch (Exception ignore) {}
        ensureTableExists();
    }

    private void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS articulos (" +
                "id SERIAL PRIMARY KEY, " +
                "titulo TEXT NOT NULL, " +
                "resumen TEXT, " +
                "revista TEXT, " +
                "year INTEGER" +
                ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("ArticuloRepositoryPostgres: ensured table articulos exists");
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo asegurar existencia de la tabla articulos", e);
        }
    }

    @Override
    public void crear(Articulo a) {
        // Si el artículo trae id > 0, intentamos insertarlo con ese id;
        // si no, dejamos que Postgres genere el id (SERIAL) y lo recuperamos.
        if (a.getId() > 0) {
            String sql = "INSERT INTO articulos(id, titulo, resumen, revista, year) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, a.getId());
                stmt.setString(2, a.getTitulo());
                stmt.setString(3, a.getResumen());
                stmt.setString(4, a.getRevista());
                stmt.setInt(5, a.getYear());
                int rows = stmt.executeUpdate();
                System.out.println("ArticuloRepositoryPostgres.crear: inserted with explicit id, rows=" + rows);
            } catch (SQLException e) {
                throw new RuntimeException("Error al crear artículo con id explícito", e);
            }
        } else {
            String sql = "INSERT INTO articulos(titulo, resumen, revista, year) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, a.getTitulo());
                stmt.setString(2, a.getResumen());
                stmt.setString(3, a.getRevista());
                stmt.setInt(4, a.getYear());
                int rows = stmt.executeUpdate();
                System.out.println("ArticuloRepositoryPostgres.crear: inserted without id, rows=" + rows);
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        System.out.println("ArticuloRepositoryPostgres.crear: generatedId=" + generatedId);
                        // actualizar el id del objeto dominio si existe setter
                        try {
                            a.setId(generatedId);
                        } catch (NoSuchMethodError | Exception ignore) {
                            // si la clase dominio no tiene setId, ignorar
                        }
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Error al crear artículo (autogenerado)", e);
            }
        }
    }

    @Override
    public List<Articulo> listar() {
        List<Articulo> lista = new ArrayList<>();
        String sql = "SELECT * FROM articulos";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Articulo a = new Articulo(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumen"),
                        rs.getString("revista"),
                        rs.getInt("year")
                );
                lista.add(a);
            }
            System.out.println("ArticuloRepositoryPostgres.listar: retrieved " + lista.size() + " rows");

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar artículos", e);
        }

        return lista;
    }

    @Override
    public Articulo buscar(int id) {
        String sql = "SELECT * FROM articulos WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Articulo found = new Articulo(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumen"),
                        rs.getString("revista"),
                        rs.getInt("year")
                );
                System.out.println("ArticuloRepositoryPostgres.buscar: found id=" + id);
                return found;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar artículo", e);
        }
        System.out.println("ArticuloRepositoryPostgres.buscar: not found id=" + id);
        return null;
    }

    @Override
    public void actualizar(Articulo a) {
        String sql = "UPDATE articulos SET titulo = ?, resumen = ?, revista = ?, year = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, a.getTitulo());
            stmt.setString(2, a.getResumen());
            stmt.setString(3, a.getRevista());
            stmt.setInt(4, a.getYear());
            stmt.setInt(5, a.getId());
            int rows = stmt.executeUpdate();
            System.out.println("ArticuloRepositoryPostgres.actualizar: rows=" + rows + " for id=" + a.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar artículo", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM articulos WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            System.out.println("ArticuloRepositoryPostgres.eliminar: rows=" + rows + " for id=" + id);
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar artículo", e);
        }
    }

    public Connection getConnection() {
        return this.conn;
    }
}