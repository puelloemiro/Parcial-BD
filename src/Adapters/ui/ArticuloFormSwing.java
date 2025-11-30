package Adapters.ui;

import Domain.Articulo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;


public class ArticuloFormSwing extends JDialog {

    private final JTextField idField = new JTextField(8);
    private final JTextField tituloField = new JTextField(30);
    private final JTextField revistaField = new JTextField(20);
    private final JTextArea resumenArea = new JTextArea(6, 30);
    private final JTextField yearField = new JTextField(6);

    private boolean saved = false;
    private Articulo articulo;

    public ArticuloFormSwing(Window owner) {
        super(owner, "Articulo", ModalityType.APPLICATION_MODAL);
        init();
    }

    private void init() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("ID:"), c);
        c.gridx = 1; form.add(idField, c);

        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Título:"), c);
        c.gridx = 1; form.add(tituloField, c);

        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Revista:"), c);
        c.gridx = 1; form.add(revistaField, c);

        c.gridx = 0; c.gridy = 3; form.add(new JLabel("Resumen:"), c);
        c.gridx = 1; form.add(new JScrollPane(resumenArea), c);

        c.gridx = 0; c.gridy = 4; form.add(new JLabel("Año:"), c);
        c.gridx = 1; form.add(yearField, c);

        panel.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton save = new JButton("Guardar");
        save.addActionListener(this::onSave);
        JButton cancel = new JButton("Cancelar");
        cancel.addActionListener(e -> { saved = false; setVisible(false); });
        buttons.add(save); buttons.add(cancel);
        panel.add(buttons, BorderLayout.SOUTH);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void onSave(ActionEvent e) {
        try {
            int id = 0;
            String idText = idField.getText().trim();
            if (!idText.isEmpty()) {
                try {
                    id = Integer.parseInt(idText);
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "ID inválido: debe ser un número o vacío para autogenerar");
                    return;
                }
            }

            int year = 0;
            String yearText = yearField.getText().trim();
            if (!yearText.isEmpty()) {
                try {
                    year = Integer.parseInt(yearText);
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "Año inválido: debe ser un número");
                    return;
                }
            }

            String titulo = tituloField.getText().trim();
            String revista = revistaField.getText().trim();
            String resumen = resumenArea.getText().trim();

            if (titulo.isEmpty()) { JOptionPane.showMessageDialog(this, "El título es requerido"); return; }

            articulo = new Articulo(id, titulo, resumen, revista, year);
            saved = true;
            setVisible(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en el formulario: " + ex.getMessage());
        }
    }

    public void setArticulo(Articulo a) {
        this.articulo = a;
        if (a == null) {
            idField.setText("");
            idField.setEditable(true);
            tituloField.setText("");
            revistaField.setText("");
            resumenArea.setText("");
            yearField.setText("");
        } else {
            idField.setText(String.valueOf(a.getId()));
            idField.setEditable(false); // no permitir cambiar id existente
            tituloField.setText(a.getTitulo());
            revistaField.setText(a.getRevista());
            resumenArea.setText(a.getResumen());
            yearField.setText(String.valueOf(a.getYear()));
        }
    }

    public Articulo getArticulo() { return articulo; }
    public boolean isSaved() { return saved; }
}
