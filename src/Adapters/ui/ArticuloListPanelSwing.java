package Adapters.ui;

import Adapters.BackupExecutor;
import Application.ArticuloService;
import Domain.Articulo;
import Infraestructure.ArticuloRepositoryPostgres;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * Panel Swing que lista articulos y ofrece botones CRUD.
 * Actúa como adapter de UI (entrada) y delega en el servicio de aplicación.
 */
public class ArticuloListPanelSwing extends JPanel {

    private final ArticuloService service;
    private final JTable table;
    private final DefaultTableModel model;
    private final JButton backupButton;
    private final JLabel statusLabel;

    public ArticuloListPanelSwing(ArticuloService service) {
        this.service = service;
        setLayout(new BorderLayout(8,8));

        statusLabel = new JLabel();
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        add(statusLabel, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID","Título","Revista","Año"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refresh = new JButton("Refrescar");
        JButton add = new JButton("Nuevo");
        JButton edit = new JButton("Editar");
        JButton del = new JButton("Eliminar");
        backupButton = new JButton("Respaldar");

        refresh.addActionListener(e -> { loadData(); updateStatus(); });
        add.addActionListener(e -> { onAdd(); updateStatus(); });
        edit.addActionListener(e -> { onEdit(); updateStatus(); });
        del.addActionListener(e -> { onDelete(); updateStatus(); });
        backupButton.addActionListener(e -> onBackup());

        buttons.add(refresh); buttons.add(add); buttons.add(edit); buttons.add(del); buttons.add(backupButton);
        add(buttons, BorderLayout.SOUTH);

        // habilitar/deshabilitar backup según el repositorio actual
        updateBackupAvailability();
        updateStatus();

        loadData();
    }

    private void updateBackupAvailability() {
        boolean isPostgres = service.getRepository() instanceof ArticuloRepositoryPostgres;
        backupButton.setEnabled(isPostgres);
        if (!isPostgres) {
            backupButton.setToolTipText("Respaldar solo disponible cuando la aplicación está conectada a Postgres (arrancar con argumento 'postgres' o configurar variables)");
        } else {
            backupButton.setToolTipText("Crear respaldo en la base Postgres configurada");
        }
    }

    private void updateStatus() {
        boolean isPostgres = service.getRepository() instanceof ArticuloRepositoryPostgres;
        if (isPostgres) {
            ArticuloRepositoryPostgres repo = (ArticuloRepositoryPostgres) service.getRepository();
            try {
                if (repo.getConnection() != null && !repo.getConnection().isClosed()) {
                    statusLabel.setText("Estado: Conectado a Postgres (BD: " + repo.getConnection().getCatalog() + ")");
                } else {
                    statusLabel.setText("Estado: Conectado a Postgres (conexión cerrada)");
                }
            } catch (Exception ex) {
                statusLabel.setText("Estado: Conectado a Postgres (no se pudo obtener info de conexión)");
            }
        } else {
            statusLabel.setText("Estado: Usando repositorio en memoria (los cambios NO se guardarán en la base)");
        }
        updateBackupAvailability();
    }

    private void loadData() {
        model.setRowCount(0);
        List<Articulo> list = service.listarArticulos();
        for (Articulo a : list) {
            model.addRow(new Object[]{a.getId(), a.getTitulo(), a.getRevista(), a.getYear()});
        }
    }

    private Articulo selectedArticulo() {
        int r = table.getSelectedRow();
        if (r == -1) return null;
        Integer id = (Integer) model.getValueAt(r, 0);
        return service.buscarArticulo(id);
    }

    private void onAdd() {
        ArticuloFormSwing form = new ArticuloFormSwing(SwingUtilities.getWindowAncestor(this));
        form.setArticulo(null);
        form.setVisible(true);
        if (form.isSaved()) {
            try {
                service.crearArticulo(form.getArticulo());
                loadData();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Error al crear artículo: " + ex.getMessage());
            }
        }
    }

    private void onEdit() {
        Articulo sel = selectedArticulo();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Seleccione un artículo"); return; }
        ArticuloFormSwing form = new ArticuloFormSwing(SwingUtilities.getWindowAncestor(this));
        form.setArticulo(sel);
        form.setVisible(true);
        if (form.isSaved()) {
            try {
                service.actualizarArticulo(form.getArticulo());
                loadData();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage());
            }
        }
    }

    private void onDelete() {
        Articulo sel = selectedArticulo();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Seleccione un artículo"); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Eliminar artículo ID " + sel.getId() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                service.eliminarArticulo(sel.getId());
                loadData();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }

    private void onBackup() {
        // solo permitido si es postgres
        if (!(service.getRepository() instanceof ArticuloRepositoryPostgres)) {
            JOptionPane.showMessageDialog(this, "Respaldar está disponible solo cuando la aplicación está conectada a Postgres. Inicie la app con argumento 'postgres' o configure la conexión.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar archivo destino para respaldo (SQL)");
        int res = fc.showSaveDialog(SwingUtilities.getWindowAncestor(this));
        if (res != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        Path p = f.toPath();

        // Ejecutar pg_dump en un hilo separado
        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Iniciando respaldo..."));
                BackupExecutor.BackupResult r = BackupExecutor.runPgDump(p);
                SwingUtilities.invokeLater(() -> {
                    if (r.success) JOptionPane.showMessageDialog(this, "Respaldo completado: " + p.toAbsolutePath());
                    else JOptionPane.showMessageDialog(this, "Error en respaldo:\n" + r.output);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error ejecutando respaldo: " + ex.getMessage()));
            }
        }).start();
    }
}
