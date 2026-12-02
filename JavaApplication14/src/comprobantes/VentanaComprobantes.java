package comprobantes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaComprobantes extends JFrame {
    private GestorComprobantes gestor;
    private DefaultTableModel modelo;
    private JTable tabla;
    public VentanaComprobantes() {
        this(new GestorComprobantes());
    }
    public VentanaComprobantes(GestorComprobantes gestor) {
        this.gestor = gestor;
        setTitle("Comprobantes emitidos");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        modelo = new DefaultTableModel(new String[]{"N°", "Fecha", "Tipo", "Contrato", "Cliente", "DNI", "Capital", "Interes", "Base construcción", "IGV", "Total", "RUC", "Razón social"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JButton actualizar = new JButton("Actualizar lista");
        actualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTabla();
            }
        });
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(actualizar);
        add(p, BorderLayout.SOUTH);
        actualizarTabla();
    }
    public void actualizarTabla() {
        modelo.setRowCount(0);
        for (Comprobante c : gestor.getComprobantes()) {
            modelo.addRow(new Object[]{c.getNumero(), c.getFecha(), c.getTipo(), c.getContrato(), c.getCliente(), c.getDni(), String.format("S/ %.2f",c.getPago()), String.format("S/ %.2f",c.getInteres()), String.format("S/ %.2f",c.getBaseConstruccion()), String.format("S/ %.2f",c.getIgv()), String.format("S/ %.2f",c.getTotal()), c.getRuc(), c.getRazonSocial()});
        }
    }
    public GestorComprobantes getGestor() {
        return gestor;
    }
}

