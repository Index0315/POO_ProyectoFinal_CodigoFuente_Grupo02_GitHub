package avanceobra;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import proyectosdepartamentos.Proyecto;
import proyectosdepartamentos.Unidad;
import proyectosdepartamentos.VentanaProyectos;
import ventas.Venta;
import ventas.VentanaVentas;

public class VentanaAvanceObra extends JFrame {

    private GestorAvanceObra gestor;
    private DefaultTableModel modeloTorres, modeloPartidas, modeloObservaciones;
    private JTable tablaTorres, tablaPartidas, tablaObservaciones;
    private String proyectoAsignado;
    private personal.Empleado ingeniero;
    public void setIngeniero(personal.Empleado ingeniero) {
        this.ingeniero = ingeniero;
    }
    private VentanaProyectos proyectos;
    private VentanaVentas ventas;
    private JTextField txtProyecto = new JTextField(12);
    private JTextField txtTorre = new JTextField(7);
    private JTextField txtAvance = new JTextField(6);
    private JTextField contrato = new JTextField(8);
    private JTextField cliente = new JTextField(12);
    private JTextField fecha = new JTextField(10);
    private JTextField descripcion = new JTextField(24);
    private int[] indicesObservaciones = new int[200];

    public void asignarProyecto(String codigo, VentanaProyectos proyectos, VentanaVentas ventas) {
        if (proyectoAsignado == null || !proyectoAsignado.equalsIgnoreCase(codigo)) {
            txtTorre.setText("");
            txtAvance.setText("");
            contrato.setText("");
            cliente.setText("");
            fecha.setText("");
            descripcion.setText("");
        }
        this.proyectoAsignado = codigo;
        this.proyectos = proyectos;
        this.ventas = ventas;
        txtProyecto.setText(codigo);
        txtProyecto.setEditable(false);
        actualizarTorres();
        actualizarObservaciones();
    }

    private boolean proyectoPermitido(String codigo) {
        return proyectoAsignado == null || proyectoAsignado.equalsIgnoreCase(codigo);
    }

    private boolean torreValida(String codigo, String torre) {
        if (proyectos == null) return true;
        for (Proyecto p : proyectos.getProyectos()) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                for (int i = 0; i < p.getCantidadUnidades(); i++) {
                    Unidad u = p.getUnidades()[i];
                    if (u.getTorre().equalsIgnoreCase(torre)) return true;
                }
            }
        }
        return false;
    }

    private Venta ventaEntregada(String contrato) {
        if (ventas == null) return null;
        Venta v = ventas.buscarContrato(contrato);
        if (v == null || !v.getEstado().equals("Entregada")) return null;
        Proyecto p = proyectos.buscarProyectoDeUnidad(v.getUnidad());
        if (p != null && proyectoPermitido(p.getCodigo())) return v;
        return null;
    }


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
        JButton btnRegistrar = new JButton("Registrar torre");
        arriba.add(new JLabel("Proyecto:"));
        arriba.add(txtProyecto);
        arriba.add(new JLabel("Torre:"));
        arriba.add(txtTorre);
        arriba.add(btnRegistrar);
        panel.add(arriba, BorderLayout.NORTH);
        modeloTorres = new DefaultTableModel(new String[]{"Proyecto", "Torre", "Avance ponderado", "Estado"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaTorres = new JTable(modeloTorres);
        modeloPartidas = new DefaultTableModel(new String[]{"Partida", "Peso (%)", "Avance (%)", "Aporte"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaPartidas = new JTable(modeloPartidas);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaTorres), new JScrollPane(tablaPartidas));
        split.setResizeWeight(0.5);
        panel.add(split, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEditar = new JButton("Actualizar avance de partida seleccionada");
        abajo.add(new JLabel("Nuevo avance (0-100):"));
        abajo.add(txtAvance);
        abajo.add(btnEditar);
        panel.add(abajo, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String proyecto = txtProyecto.getText().trim(), torre = txtTorre.getText().trim();
                if (proyecto.isEmpty() || torre.isEmpty()) {
                    mensaje("Ingrese proyecto y torre.");
                    return;
                }
                if (!proyectoPermitido(proyecto) || !torreValida(proyecto, torre)) {
                    mensaje("La torre debe existir en su proyecto asignado.");
                    return;
                }
                if (gestor.registrarTorre(proyecto, torre)) {
                    actualizarTorres();
                    txtTorre.setText("");
                } else {
                    mensaje("No se pudo registrar. Verifique duplicados o capacidad.");
                }
            }
        });
        tablaTorres.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    actualizarPartidas();
                }
            }
        });
        btnEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int filaT = tablaTorres.getSelectedRow(), filaP = tablaPartidas.getSelectedRow();
                if (filaT < 0 || filaP < 0) {
                    mensaje("Seleccione una torre y una partida.");
                    return;
                }
                try {
                    double avance = Double.parseDouble(txtAvance.getText().trim());
                    if (!Double.isFinite(avance) || avance < 0 || avance > 100) {
                        throw new NumberFormatException();
                    }
                    TorreObra t = gestor.buscarTorre(modeloTorres.getValueAt(filaT, 0).toString(), modeloTorres.getValueAt(filaT, 1).toString());
                    if (t == null || !proyectoPermitido(t.getProyecto())) return;
                    t.getPartidas()[filaP].setPorcentaje(avance);
                    t.setIngeniero(ingeniero);
                    actualizarTorres();
                    tablaTorres.setRowSelectionInterval(filaT, filaT);
                    actualizarPartidas();
                    txtAvance.setText("");
                } catch (NumberFormatException ex) {
                    mensaje("Ingrese un porcentaje numérico entre 0 y 100.");
                }
            }
        });
        return panel;
    }

    private JPanel crearPanelObservaciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(5, 2, 6, 5));
        JButton registrar = new JButton("Registrar observación"), cerrar = new JButton("Cerrar seleccionada");
        form.add(new JLabel("Contrato:"));
        form.add(contrato);
        cliente.setEditable(false);
        fecha.setEditable(false);
        form.add(new JLabel("Cliente:"));
        form.add(cliente);
        form.add(new JLabel("Fecha:"));
        form.add(fecha);
        form.add(new JLabel("Detalle:"));
        form.add(descripcion);
        form.add(registrar);
        form.add(cerrar);
        panel.add(form, BorderLayout.NORTH);
        modeloObservaciones = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Descripción", "Fecha", "Estado"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaObservaciones = new JTable(modeloObservaciones);
        panel.add(new JScrollPane(tablaObservaciones), BorderLayout.CENTER);
        registrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (ventas != null) {
                    Venta v = ventaEntregada(contrato.getText().trim());
                    if (v == null) {
                        mensaje("Ingrese un contrato entregado de su proyecto.");
                        return;
                    }
                    cliente.setText(v.getCliente().nombreCompleto());
                    fecha.setText(java.time.LocalDate.now().toString());
                }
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
            }
        });
        cerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int fila = tablaObservaciones.getSelectedRow();
                if (fila < 0) {
                    mensaje("Seleccione una observación.");
                    return;
                }
                gestor.getObservaciones()[indicesObservaciones[fila]].cerrar();
                actualizarObservaciones();
            }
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
            if (!proyectoPermitido(t.getProyecto())) continue;
            String estado = "En construcción";
            if (t.estaTerminada()) {
                estado = "100% - Terminada";
            }
            modeloTorres.addRow(new Object[]{t.getProyecto(), t.getTorre(), String.format("%.2f%%", t.getAvancePonderado()), estado});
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
            if (ventas != null && ventaEntregada(o.getContrato()) == null) continue;
            indicesObservaciones[modeloObservaciones.getRowCount()] = i;
            String estado = "Pendiente";
            if (o.isCerrada()) {
                estado = "Cerrada";
            }
            modeloObservaciones.addRow(new Object[]{o.getContrato(), o.getCliente(), o.getDescripcion(), o.getFechaRegistro(), estado});
        }
    }

    private void mensaje(String m) {
        JOptionPane.showMessageDialog(this, m);
    }
}
