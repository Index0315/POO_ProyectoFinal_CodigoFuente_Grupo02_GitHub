package avanceobra;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import proyectosdepartamentos.Proyecto;
import proyectosdepartamentos.VentanaProyectos;
import ventas.Venta;
import ventas.VentanaVentas;

public class VentanaEntrega extends JFrame {
    private VentanaProyectos proyectos;
    private VentanaVentas ventas;
    private GestorAvanceObra avance;
    private String proyectoAsignado = "";
    private Venta[] mostradas = new Venta[200];
    private int cantidad;
    private DefaultTableModel modelo;
    private JTable tabla;

    public VentanaEntrega(VentanaProyectos proyectos, VentanaVentas ventas, GestorAvanceObra avance) {
        this.proyectos = proyectos;
        this.ventas = ventas;
        this.avance = avance;
        setTitle("Entrega de unidades");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        modelo = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Unidad", "Torre",
            "Estado", "Saldo", "Avance (%)"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JButton entregar = new JButton("Registrar entrega");
        JButton actualizar = new JButton("Actualizar");
        JPanel botones = new JPanel();
        botones.add(entregar);
        botones.add(actualizar);
        add(botones, BorderLayout.SOUTH);
        entregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                entregar();
            }
        });
        actualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTabla();
            }
        });
    }

    public void setProyectoAsignado(String codigo) {
        proyectoAsignado = codigo;
        setTitle("Entrega de unidades - " + codigo);
        actualizarTabla();
    }

    public void actualizarTabla() {
        modelo.setRowCount(0);
        cantidad = 0;
        for (Venta v : ventas.getVentas()) {
            Proyecto p = proyectos.buscarProyectoDeUnidad(v.getUnidad());
            if (p != null && p.getCodigo().equalsIgnoreCase(proyectoAsignado)
                    && (v.getEstado().equals("Contrato Firmado") || v.getEstado().equals("En Morosidad"))) {
                TorreObra t = avance.buscarTorre(p.getCodigo(), v.getUnidad().getTorre());
                double porcentaje = 0;
                if (t != null) porcentaje = t.getAvancePonderado();
                mostradas[cantidad] = v;
                cantidad++;
                modelo.addRow(new Object[]{v.getNumeroContrato(), v.getCliente().nombreCompleto(),
                    v.getUnidad().getCodigo(), v.getUnidad().getTorre(), v.getEstado(),
                    String.format("%.2f", v.getSaldo()), String.format("%.2f", porcentaje)});
            }
        }
    }

    private void entregar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta.");
            return;
        }
        Venta v = mostradas[fila];
        Proyecto p = proyectos.buscarProyectoDeUnidad(v.getUnidad());
        if (p == null || !p.getCodigo().equalsIgnoreCase(proyectoAsignado)) return;
        TorreObra t = avance.buscarTorre(p.getCodigo(), v.getUnidad().getTorre());
        if (t == null || !t.estaTerminada() || v.getSaldo() > 0 || v.interesPendiente() > 0) {
            JOptionPane.showMessageDialog(this, "La torre debe estar al 100% y la venta sin saldo.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Confirmar entrega?", "Entrega",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (v.entregar(true)) {
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "Unidad entregada.");
            } else JOptionPane.showMessageDialog(this, "No se pudo entregar la unidad.");
        }
    }
}
