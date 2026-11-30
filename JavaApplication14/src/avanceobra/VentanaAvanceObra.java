package avanceobra;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaAvanceObra extends JFrame {

    private GestorAvanceObra gestor;
    private DefaultTableModel modeloTorres, modeloPartidas, modeloObservaciones;
    private JTable tablaTorres, tablaPartidas, tablaObservaciones;

    public VentanaAvanceObra(GestorAvanceObra gestor) {
        this.gestor = gestor;
        setTitle("Gestión de avance de obra y postventa");
        setSize(850, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Avance de obra", crearPanelObra());
        tabs.addTab("Garantía / Postventa", crearPanelObservaciones());
        add(tabs);
        actualizarTorres();
    }

    private JPanel crearPanelObra() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtProyecto = new JTextField(12), txtTorre = new JTextField(7);
        JButton btnRegistrar = new JButton("Registrar torre");
        arriba.add(new JLabel("Proyecto:"));
        arriba.add(txtProyecto);
        arriba.add(new JLabel("Torre:"));
        arriba.add(txtTorre);
        arriba.add(btnRegistrar);
        panel.add(arriba, BorderLayout.NORTH);
        modeloTorres = new DefaultTableModel(new String[]{"Proyecto", "Torre", "Avance ponderado", "Estado"}, 0);
        tablaTorres = new JTable(modeloTorres);
        modeloPartidas = new DefaultTableModel(new String[]{"Partida", "Peso (%)", "Avance (%)", "Aporte"}, 0);
        tablaPartidas = new JTable(modeloPartidas);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaTorres), new JScrollPane(tablaPartidas));
        split.setResizeWeight(0.5);
        panel.add(split, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtAvance = new JTextField(6);
        JButton btnEditar = new JButton("Actualizar avance de partida seleccionada");
        abajo.add(new JLabel("Nuevo avance (0-100):"));
        abajo.add(txtAvance);
        abajo.add(btnEditar);
        panel.add(abajo, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> {
            String proyecto = txtProyecto.getText().trim(), torre = txtTorre.getText().trim();
            if (proyecto.isEmpty() || torre.isEmpty()) {
                mensaje("Ingrese proyecto y torre.");
                return;
            }
            if (gestor.registrarTorre(proyecto, torre)) {
                actualizarTorres();
                txtTorre.setText("");
            } else {
                mensaje("No se pudo registrar. Verifique duplicados o capacidad.");
            }
        });
        tablaTorres.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarPartidas();
            }
        });
        btnEditar.addActionListener(e -> {
            int filaT = tablaTorres.getSelectedRow(), filaP = tablaPartidas.getSelectedRow();
            if (filaT < 0 || filaP < 0) {
                mensaje("Seleccione una torre y una partida.");
                return;
            }
            try {
                double avance = Double.parseDouble(txtAvance.getText().trim());
                if (avance < 0 || avance > 100) {
                    throw new NumberFormatException();
                }
                TorreObra t = gestor.buscarTorre(modeloTorres.getValueAt(filaT, 0).toString(), modeloTorres.getValueAt(filaT, 1).toString());
                t.getPartidas()[filaP].setPorcentaje(avance);
                actualizarTorres();
                tablaTorres.setRowSelectionInterval(filaT, filaT);
                actualizarPartidas();
                txtAvance.setText("");
            } catch (NumberFormatException ex) {
                mensaje("Ingrese un porcentaje numérico entre 0 y 100.");
            }
        });
        return panel;
    }

    private JPanel crearPanelObservaciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField contrato = new JTextField(8), cliente = new JTextField(12), fecha = new JTextField(10);
        JTextField descripcion = new JTextField(24);
        JButton registrar = new JButton("Registrar observación"), cerrar = new JButton("Cerrar seleccionada");
        form.add(new JLabel("Contrato:"));
        form.add(contrato);
        form.add(new JLabel("Cliente:"));
        form.add(cliente);
        form.add(new JLabel("Fecha:"));
        form.add(fecha);
        form.add(new JLabel("Detalle:"));
        form.add(descripcion);
        form.add(registrar);
        form.add(cerrar);
        panel.add(form, BorderLayout.NORTH);
        modeloObservaciones = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Descripción", "Fecha", "Estado"}, 0);
        tablaObservaciones = new JTable(modeloObservaciones);
        panel.add(new JScrollPane(tablaObservaciones), BorderLayout.CENTER);
        registrar.addActionListener(e -> {
            if (contrato.getText().trim().isEmpty() || cliente.getText().trim().isEmpty() || descripcion.getText().trim().isEmpty() || fecha.getText().trim().isEmpty()) {
                mensaje("Complete todos los campos.");
                return;
            }
            if (gestor.registrarObservacion(contrato.getText().trim(), cliente.getText().trim(), descripcion.getText().trim(), fecha.getText().trim())) {
                actualizarObservaciones();
                descripcion.setText("");
            } else {
                mensaje("Se alcanzó la capacidad de observaciones.");
            }
        });
        cerrar.addActionListener(e -> {
            int fila = tablaObservaciones.getSelectedRow();
            if (fila < 0) {
                mensaje("Seleccione una observación.");
                return;
            }
            gestor.getObservaciones()[fila].cerrar();
            actualizarObservaciones();
        });
        actualizarObservaciones();
        return panel;
    }

    private void actualizarTorres() {
        if (modeloTorres == null) {
            return;
        }
        modeloTorres.setRowCount(0);
        for (int i = 0; i < gestor.getCantidadTorres(); i++) {
            TorreObra t = gestor.getTorres()[i];
            modeloTorres.addRow(new Object[]{t.getProyecto(), t.getTorre(), String.format("%.2f%%", t.getAvancePonderado()), t.estaTerminada() ? "100% - Terminada" : "En construcción"});
        }
        actualizarPartidas();
    }

    private void actualizarPartidas() {
        if (modeloPartidas == null) {
            return;
        }
        modeloPartidas.setRowCount(0);
        int fila = tablaTorres.getSelectedRow();
        if (fila < 0) {
            return;
        }
        TorreObra t = gestor.buscarTorre(modeloTorres.getValueAt(fila, 0).toString(), modeloTorres.getValueAt(fila, 1).toString());
        if (t == null) {
            return;
        }
        for (PartidaObra p : t.getPartidas()) {
            modeloPartidas.addRow(new Object[]{p.getNombre(), p.getPeso(), p.getPorcentaje(), String.format("%.2f", p.getAporte())});
        }
    }

    private void actualizarObservaciones() {
        if (modeloObservaciones == null) {
            return;
        }
        modeloObservaciones.setRowCount(0);
        for (int i = 0; i < gestor.getCantidadObservaciones(); i++) {
            ObservacionGarantia o = gestor.getObservaciones()[i];
            modeloObservaciones.addRow(new Object[]{o.getContrato(), o.getCliente(), o.getDescripcion(), o.getFechaRegistro(), o.isCerrada() ? "Cerrada" : "Pendiente"});
        }
    }

    private void mensaje(String m) {
        JOptionPane.showMessageDialog(this, m);
    }
}
