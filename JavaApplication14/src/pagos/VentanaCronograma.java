package pagos;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import ventas.Venta;
import ventas.Cuota;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class VentanaCronograma extends JFrame {

    private GestorCronograma gestor;
    private JTextField txtContrato, txtNumeroCuota, txtMonto;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblResumen;

    public VentanaCronograma(GestorCronograma gestor) {
        this.gestor = gestor;
        setTitle("Cronograma de pagos");
        setSize(900, 570);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JPanel arriba = new JPanel(new GridLayout(0, 2, 8, 6));
        arriba.setBorder(BorderFactory.createTitledBorder("Consulta de venta y registro de pagos"));
        txtContrato = new JTextField();
        txtNumeroCuota = new JTextField();
        txtMonto = new JTextField();
        arriba.add(new JLabel("Número de contrato:"));
        arriba.add(txtContrato);
        arriba.add(new JLabel("Número de cuota:"));
        arriba.add(txtNumeroCuota);
        arriba.add(new JLabel("Monto a pagar:"));
        arriba.add(txtMonto);
        JButton btnConsultar = new JButton("Consultar cronograma");
        JButton btnPagar = new JButton("Registrar pago");
        JButton btnActualizar = new JButton("Actualizar morosidad");
        arriba.add(btnConsultar);
        arriba.add(btnPagar);
        arriba.add(btnActualizar);
        add(arriba, BorderLayout.NORTH);
        modelo = new DefaultTableModel(new Object[]{"Cuota", "Vencimiento", "Monto", "Pagado", "Pendiente", "Interes", "Estado"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        lblResumen = new JLabel("Ingrese un número de contrato para consultar sus cuotas.");
        lblResumen.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(lblResumen, BorderLayout.SOUTH);
        btnConsultar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                consultar();
            }
        });
        btnPagar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pagar();
            }
        });
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestor.actualizarEstados(LocalDate.now());
                consultar();
                JOptionPane.showMessageDialog(VentanaCronograma.this, "Estados de ventas actualizados.");
            }
        });
    }

    private void consultar() {
        String contrato = txtContrato.getText().trim();
        Venta venta = gestor.buscarVenta(contrato);
        modelo.setRowCount(0);
        if (venta == null) {
            lblResumen.setText("No se encontró la venta con contrato " + contrato);
            return;
        }
        venta.actualizarMorosidad(LocalDate.now());
        Cuota[] cuotas = venta.getCronograma();
        for (int i = 0; i < venta.getCantidadCronograma(); i++) {
            Cuota c = cuotas[i];
            double pendiente = Math.max(0, c.getMonto() - c.getPagado());
            String estado = "Pendiente";
            if (c.isPagada()) {
                estado = "Pagada";
            } else if (!venta.getEstado().equals("Separada") && c.getFechaVencimiento().isBefore(LocalDate.now())) {
                estado = "Vencida";
            }
            double interes = 0;
            if (venta.getEstado().equals("Contrato Firmado") || venta.getEstado().equals("En Morosidad")) {
                interes = c.calcularInteres(LocalDate.now());
            }
            if (venta.getEstado().equals("Desistida")) {
                estado = "Cancelada";
                pendiente = 0;
            }
            modelo.addRow(new Object[]{c.getNumero(), c.getFechaVencimiento(), formatoMonto(c.getMonto()), formatoMonto(c.getPagado()), formatoMonto(pendiente), formatoMonto(interes), estado});
        }
        lblResumen.setText("Contrato: " + venta.getNumeroContrato() + " | Cliente: " + venta.getCliente().getNombres() + " " + venta.getCliente().getApellidos() + " | Estado: " + venta.getEstado() + " | Saldo: " + formatoMonto(venta.getSaldo()) + " | Pagado en cuotas: " + formatoMonto(gestor.calcularTotalPagado(venta)) + " | Interes: " + formatoMonto(venta.interesPendiente()));
    }

    private String formatoMonto(double monto) {
        return String.format("S/ %.2f", monto);
    }

    private void pagar() {
        try {
            String contrato = txtContrato.getText().trim();
            int n = Integer.parseInt(txtNumeroCuota.getText().trim());
            double monto = Double.parseDouble(txtMonto.getText().trim());
            if (monto <= 0) {
                throw new IllegalArgumentException();
            }
            if (gestor.registrarPago(contrato, n, monto)) {
                JOptionPane.showMessageDialog(this, "Pago registrado correctamente.");
                consultar();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el pago. Verifique contrato, cuota, estado de venta y monto.", "Pago rechazado", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ingrese número de cuota y monto válido (mayor que cero).", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }
}
