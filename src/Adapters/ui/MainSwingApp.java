package Adapters.ui;

import Adapters.InMemoryArticuloRepository;
import Adapters.PostgresConnectionProvider;
import Application.ArticuloService;
import Domain.Articulo;
import Infraestructure.ArticuloRepositoryPostgres;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Aplicación Swing que usa la arquitectura hexagonal: UI -> Application -> Domain -> Adapter (InMemory o Postgres)
 */
public class MainSwingApp {

    public static void main(String[] args) {
        ArticuloService service;

        boolean triedPostgres = false;

        if (args.length > 0 && "postgres".equalsIgnoreCase(args[0])) {
            try {
                Connection conn = PostgresConnectionProvider.getConnection();
                ArticuloRepositoryPostgres repo = new ArticuloRepositoryPostgres(conn);
                service = new ArticuloService(repo);
                triedPostgres = true;
                System.out.println("Conectado a Postgres usando configuración de entorno/propiedades.");
            } catch (RuntimeException | SQLException ex) {
                System.err.println("Error conectando a Postgres (env/props): " + ex.getMessage());
                javax.swing.JOptionPane.showMessageDialog(null, "Error conectando a Postgres (variables/props): " + ex.getMessage() + "\nSe usará repositorio en memoria.", "Conexión Postgres", javax.swing.JOptionPane.WARNING_MESSAGE);
                InMemoryArticuloRepository repo = new InMemoryArticuloRepository();
                service = new ArticuloService(repo);
            }
        } else {
            // Intentar conectar con las credenciales locales proporcionadas
            // URL y credenciales indicadas por el usuario
            final String localUrl = "jdbc:postgresql://localhost:5433/DesarrolloU4";
            final String localUser = "postgres";
            final String localPass = "123456";

            try {
                Connection conn = PostgresConnectionProvider.getConnection(localUrl, localUser, localPass);
                ArticuloRepositoryPostgres repo = new ArticuloRepositoryPostgres(conn);
                service = new ArticuloService(repo);
                triedPostgres = true;
                System.out.println("Conectado a Postgres usando credenciales locales por defecto.");
            } catch (SQLException ex) {
                System.err.println("No se pudo conectar con credenciales locales: " + ex.getMessage());
                javax.swing.JOptionPane.showMessageDialog(null, "No se pudo conectar a Postgres con las credenciales locales: " + ex.getMessage() + "\nSe usará repositorio en memoria.", "Conexión Postgres", javax.swing.JOptionPane.WARNING_MESSAGE);
                // Si falla, usar repositorio en memoria como fallback
                InMemoryArticuloRepository repo = new InMemoryArticuloRepository();
                service = new ArticuloService(repo);
            }
        }

        final ArticuloService svc = service;
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            JFrame frame = new JFrame("CRUD Artículos - UI Swing");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(new ArticuloListPanelSwing(svc), BorderLayout.CENTER);
            frame.setSize(800,600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
