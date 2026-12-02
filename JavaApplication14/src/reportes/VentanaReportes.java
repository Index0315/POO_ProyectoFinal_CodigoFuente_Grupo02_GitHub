package reportes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import proyectosdepartamentos.*;
import ventas.*;
import avanceobra.*;
import personal.Empleado;

public class VentanaReportes extends JFrame {
    private VentanaProyectos proyectos;
    private VentanaVentas ventas;
    private GestorAvanceObra avance;
    private DefaultTableModel inventario, productividad, morosidad, ingresos;
    private JTextField desde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private JTextField hasta = new JTextField(LocalDate.now().toString(), 10);
    private JLabel totalIngresos = new JLabel("Total: S/ 0.00");
    private JLabel totalMora = new JLabel("Total vencido: S/ 0.00");
    private JLabel totalUnidades = new JLabel("Total de unidades: 0");
    private JLabel totalVentas = new JLabel("Ventas cerradas: 0");

    public VentanaReportes() {
        this(null, null, null);
    }

    public VentanaReportes(VentanaProyectos proyectos, VentanaVentas ventas, GestorAvanceObra avance) {
        this.proyectos = proyectos;
        this.ventas = ventas;
        this.avance = avance;
        setTitle("Reportes gerenciales");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        inventario = modelo(new String[]{"Proyecto", "Torre", "Disponibles", "Separadas", "Vendidas", "Entregadas", "% vendido"});
        productividad = modelo(new String[]{"Empleado", "DNI", "Rol", "Proyecto", "Ventas cerradas", "Monto vendido", "Avance (%)"});
        morosidad = modelo(new String[]{"Cliente", "Contrato", "Proyecto", "Adeudado", "Dias atraso"});
        ingresos = modelo(new String[]{"Fecha", "Proyecto", "Unidad", "Concepto", "Monto (S/)"});
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventario", panel(inventario, totalUnidades));
        tabs.addTab("Productividad", panel(productividad, totalVentas));
        tabs.addTab("Cartera morosa", panel(morosidad, totalMora));
        JPanel p = panel(ingresos, totalIngresos);
        JPanel fechas = new JPanel();
        fechas.add(new JLabel("Desde (AAAA-MM-DD):"));
        fechas.add(desde);
        fechas.add(new JLabel("Hasta:"));
        fechas.add(hasta);
        p.add(fechas, BorderLayout.NORTH);
        tabs.addTab("Ingresos por fechas", p);
        add(tabs);
        actualizarDatos();
    }

    private DefaultTableModel modelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel panel(DefaultTableModel modelo, JLabel total) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        JPanel abajo = new JPanel();
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarDatos();
            }
        });
        abajo.add(actualizar);
        abajo.add(total);
        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    public void actualizarDatos() {
        if (ventas != null) {
            for (Venta v : ventas.getVentas()) v.actualizarMorosidad(LocalDate.now());
        }
        actualizarInventario();
        actualizarProductividad();
        actualizarMorosidad();
        actualizarIngresos();
    }

    private void actualizarInventario() {
        inventario.setRowCount(0);
        if (proyectos == null) return;
        int totalGeneral = 0;
        for (Proyecto p : proyectos.getProyectos()) {
            Unidad[] unidades = p.getUnidades();
            for (int i = 0; i < p.getCantidadUnidades(); i++) {
                String torre = unidades[i].getTorre();
                boolean repetida = false;
                for (int j = 0; j < i; j++) {
                    if (unidades[j].getTorre().equalsIgnoreCase(torre)) repetida = true;
                }
                if (repetida) continue;
                int disponibles = 0, separadas = 0, vendidas = 0, entregadas = 0;
                for (int j = 0; j < p.getCantidadUnidades(); j++) {
                    Unidad u = unidades[j];
                    if (u.getTorre().equalsIgnoreCase(torre)) {
                        if (u.getEstado().equals("Disponible")) disponibles++;
                        if (u.getEstado().equals("Separada")) separadas++;
                        if (u.getEstado().equals("Vendida")) vendidas++;
                        if (u.getEstado().equals("Entregada")) entregadas++;
                    }
                }
                int total = disponibles + separadas + vendidas + entregadas;
                totalGeneral += total;
                double porcentaje = 0;
                if (total > 0) porcentaje = (vendidas + entregadas) * 100.0 / total;
                inventario.addRow(new Object[]{p.toString(), torre, disponibles, separadas, vendidas, entregadas, String.format("%.1f%%", porcentaje)});
            }
        }
        totalUnidades.setText("Total de unidades: " + totalGeneral);
    }

    private String proyectoVenta(Venta v) {
        if (!v.getCodigoProyecto().isEmpty()) return v.getCodigoProyecto();
        if (proyectos == null) return "";
        Proyecto p = proyectos.buscarProyectoDeUnidad(v.getUnidad());
        if (p == null) return "";
        return p.getCodigo();
    }

    private boolean ventaCerrada(Venta v) {
        return v.getEstado().equals("Contrato Firmado") || v.getEstado().equals("En Morosidad") || v.getEstado().equals("Entregada");
    }

    private void actualizarProductividad() {
        productividad.setRowCount(0);
        int total = 0;
        double montoTotal = 0;
        if (ventas != null) {
            Venta[] lista = ventas.getVentas();
            for (int i = 0; i < lista.length; i++) {
                Venta v = lista[i];
                Empleado asesor = v.getAsesor();
                if (asesor == null || !ventaCerrada(v)) continue;
                String proyecto = proyectoVenta(v);
                boolean repetido = false;
                for (int j = 0; j < i; j++) {
                    Venta otra = lista[j];
                    if (ventaCerrada(otra) && otra.getAsesor() != null && otra.getAsesor().getDni().equals(asesor.getDni())
                            && proyectoVenta(otra).equals(proyecto)) repetido = true;
                }
                if (repetido) continue;
                int cantidad = 0;
                double monto = 0;
                for (Venta otra : lista) {
                    if (ventaCerrada(otra) && otra.getAsesor() != null && otra.getAsesor().getDni().equals(asesor.getDni())
                            && proyectoVenta(otra).equals(proyecto)) {
                        cantidad++;
                        monto += otra.getPrecioFinal();
                    }
                }
                total += cantidad;
                montoTotal += monto;
                productividad.addRow(new Object[]{asesor.nombreCompleto(), asesor.getDni(), "Asesor Inmobiliario", proyecto, cantidad, String.format("%.2f", monto), "-"});
            }
        }
        if (avance != null) {
            TorreObra[] torres = avance.getTorres();
            for (int i = 0; i < avance.getCantidadTorres(); i++) {
                TorreObra t = torres[i];
                Empleado ingeniero = t.getIngeniero();
                if (ingeniero == null) continue;
                boolean repetido = false;
                for (int j = 0; j < i; j++) {
                    if (mismoIngeniero(t, torres[j])) repetido = true;
                }
                if (repetido) continue;
                double suma = 0;
                int cantidad = 0;
                for (int j = 0; j < avance.getCantidadTorres(); j++) {
                    if (mismoIngeniero(t, torres[j])) {
                        suma += torres[j].getAvancePonderado();
                        cantidad++;
                    }
                }
                productividad.addRow(new Object[]{ingeniero.nombreCompleto(), ingeniero.getDni(), "Ingeniero Residente", t.getProyecto(), "-", "-", String.format("%.1f", suma / cantidad)});
            }
        }
        totalVentas.setText("Ventas cerradas: " + total + " | Monto: S/ " + String.format("%.2f", montoTotal));
    }

    private boolean mismoIngeniero(TorreObra a, TorreObra b) {
        return a.getIngeniero() != null && b.getIngeniero() != null
                && a.getIngeniero().getDni().equals(b.getIngeniero().getDni())
                && a.getProyecto().equalsIgnoreCase(b.getProyecto());
    }

    private void actualizarMorosidad() {
        morosidad.setRowCount(0);
        if (ventas == null) return;
        LocalDate hoy = LocalDate.now();
        double total = 0;
        for (Venta v : ventas.getVentas()) {
            if (!ventaCerrada(v) || v.getEstado().equals("Entregada")) continue;
            double deuda = 0;
            long dias = 0;
            for (int i = 0; i < v.getCantidadCronograma(); i++) {
                Cuota c = v.getCronograma()[i];
                if (!c.isPagada() && c.getFechaVencimiento().isBefore(hoy)) {
                    deuda += c.getMonto() - c.getPagado() + c.calcularInteres(hoy);
                    long atraso = hoy.toEpochDay() - c.getFechaVencimiento().toEpochDay();
                    if (atraso > dias) dias = atraso;
                }
            }
            if (deuda > 0) {
                total += deuda;
                morosidad.addRow(new Object[]{v.getCliente().nombreCompleto(), v.getNumeroContrato(), proyectoVenta(v), String.format("%.2f", deuda), dias});
            }
        }
        totalMora.setText("Total vencido: S/ " + String.format("%.2f", total));
    }

    private void actualizarIngresos() {
        ingresos.setRowCount(0);
        if (ventas == null) return;
        try {
            LocalDate inicio = LocalDate.parse(desde.getText().trim());
            LocalDate fin = LocalDate.parse(hasta.getText().trim());
            if (fin.isBefore(inicio)) throw new IllegalArgumentException();
            double total = 0;
            for (Venta v : ventas.getVentas()) {
                for (int i = 0; i < v.getCantidadIngresos(); i++) {
                    LocalDate fecha = v.getFechaIngreso(i);
                    if (!fecha.isBefore(inicio) && !fecha.isAfter(fin)) {
                        double monto = v.getMontoIngreso(i);
                        total += monto;
                        if (v.getConceptoIngreso(i).equals("Interes moratorio")) {
                            agregarIngreso(v, fecha, "Intereses moratorios", monto);
                        } else if (v.getPrecioFinal() > 0) {
                            // Distribucion proporcional del capital entre conceptos.
                            double extras = Math.round(monto * v.getPrecioAdicionalesNeto() / v.getPrecioFinal() * 100) / 100.0;
                            double paquetes = Math.round(monto * v.getPrecioPaquetesNeto() / v.getPrecioFinal() * 100) / 100.0;
                            if (extras + paquetes > monto) paquetes = Math.max(0, monto - extras);
                            agregarIngreso(v, fecha, "Unidad inmobiliaria", monto - extras - paquetes);
                            agregarIngreso(v, fecha, "Adicionales", extras);
                            agregarIngreso(v, fecha, "Paquetes", paquetes);
                        }
                    }
                }
            }
            totalIngresos.setText("Total del rango: S/ " + String.format("%.2f", total));
        } catch (Exception ex) {
            totalIngresos.setText("Rango invalido");
            JOptionPane.showMessageDialog(this, "Ingrese fechas validas (AAAA-MM-DD).");
        }
    }
    private void agregarIngreso(Venta v, LocalDate fecha, String concepto, double monto) {
        if (monto > 0) ingresos.addRow(new Object[]{fecha, proyectoVenta(v), v.getUnidad().getCodigo(), concepto, String.format("%.2f", monto)});
    }
}
