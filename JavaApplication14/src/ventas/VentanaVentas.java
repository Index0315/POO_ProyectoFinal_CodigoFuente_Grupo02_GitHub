package ventas;

import clientes.*;
import proyectosdepartamentos.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

public class VentanaVentas extends JFrame {

    private proyectosdepartamentos.VentanaProyectos ventanaProyectos;
    private clientes.VentanaClientes ventanaClientes;
    private avanceobra.GestorAvanceObra gestorAvance;
    private comprobantes.GestorComprobantes gestorComprobantes;
    private Venta[] ventas = new Venta[200];
    private int nVentas = 0;
    private int correlativo = 1;
    private JComboBox<Proyecto> cbProyecto = new JComboBox<>();
    private JComboBox<Cliente> cbCliente = new JComboBox<>();
    private JComboBox<Unidad> cbUnidad = new JComboBox<>();
    private JTextField tfInicial = new JTextField("0", 8), tfCuotas = new JTextField("12", 5), tfSeparacion = new JTextField("500", 7);
    private DefaultTableModel modelo = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Unidad/Torre", "Tipo", "Precio", "Inicial", "Cuotas", "Estado", "Saldo"}, 0);
    private JTable tabla = new JTable(modelo);

    public VentanaVentas() {
        this(null, null, null, null);
    }

    public VentanaVentas(proyectosdepartamentos.VentanaProyectos proyectos, clientes.VentanaClientes clientes) {
        this(proyectos, clientes, null, null);
    }

    public VentanaVentas(proyectosdepartamentos.VentanaProyectos proyectos, clientes.VentanaClientes clientes, avanceobra.GestorAvanceObra avance) {
        this(proyectos, clientes, avance, null);
    }

    public VentanaVentas(proyectosdepartamentos.VentanaProyectos proyectos, clientes.VentanaClientes clientes, avanceobra.GestorAvanceObra avance, comprobantes.GestorComprobantes comprobantes) {
        this.ventanaProyectos = proyectos;
        this.ventanaClientes = clientes;
        this.gestorAvance = avance;
        this.gestorComprobantes = comprobantes;
        setTitle("Separaciones y ventas");
        setSize(1050, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        crearInterfaz();
    }

    public void actualizarListas() {
        cbProyecto.removeAllItems();
        cbCliente.removeAllItems();
        if (ventanaProyectos != null) for (Proyecto p : ventanaProyectos.getProyectos()) cbProyecto.addItem(p);
        if (ventanaClientes != null) for (Cliente c : ventanaClientes.getClientes()) cbCliente.addItem(c);
        actualizarUnidades();
    }

    private void crearInterfaz() {
        JPanel top = new JPanel(new GridLayout(0, 2, 8, 5));
        top.setBorder(BorderFactory.createTitledBorder("Registrar separación / venta"));
        if (ventanaProyectos != null) {
            for (Proyecto p : ventanaProyectos.getProyectos()) cbProyecto.addItem(p);
        }
        if (ventanaClientes != null) {
            for (Cliente c : ventanaClientes.getClientes()) cbCliente.addItem(c);
        }
        cbProyecto.addActionListener(e -> actualizarUnidades());
        cbCliente.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Cliente) {
                    Cliente c = (Cliente) v;
                    setText(c.getDni() + " - " + c.nombreCompleto() + " (" + c.getModalidad().getNombre() + ")");
                }
                return this;
            }
        });
        cbProyecto.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Proyecto) {
                    setText(((Proyecto) v).getCodigo() + " - " + ((Proyecto) v).getNombre());
                }
                return this;
            }
        });
        cbUnidad.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Unidad) {
                    Unidad u = (Unidad) v;
                    setText(u.getCodigo() + " / Torre " + u.getTorre() + " / " + u.getTipo() + " / S/ " + String.format(Locale.US, "%.2f", u.calcularPrecio()) + " / " + u.getEstado());
                }
                return this;
            }
        });
        top.add(new JLabel("Proyecto:"));
        top.add(cbProyecto);
        top.add(new JLabel("Cliente:"));
        top.add(cbCliente);
        top.add(new JLabel("Departamento disponible:"));
        top.add(cbUnidad);
        top.add(new JLabel("Cuota inicial (S/):"));
        top.add(tfInicial);
        top.add(new JLabel("Cuotas directas (1 a 24):"));
        top.add(tfCuotas);
        top.add(new JLabel("Pago de separación (S/):"));
        top.add(tfSeparacion);
        JButton registrar = new JButton("Registrar separación"), firmar = new JButton("Firmar contrato"), pagar = new JButton("Registrar pago de cuota"), desistir = new JButton("Desistir"), entregar = new JButton("Registrar entrega"), cronograma = new JButton("Ver cronograma / historial");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : new JButton[]{registrar, firmar, pagar, desistir, entregar, cronograma}) {
            acciones.add(b);
        }
        registrar.addActionListener(e -> registrarVenta());
        firmar.addActionListener(e -> firmar());
        pagar.addActionListener(e -> pagar());
        desistir.addActionListener(e -> desistir());
        entregar.addActionListener(e -> entregar());
        cronograma.addActionListener(e -> verDetalle());
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(top, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        actualizarUnidades();
    }

    private void actualizarUnidades() {
        cbUnidad.removeAllItems();
        Proyecto p = (Proyecto) cbProyecto.getSelectedItem();
        if (p != null) {
            for (int i = 0; i < p.getCantidadUnidades(); i++) {
                Unidad u = p.getUnidades()[i];
                if (u.getEstado().equalsIgnoreCase("Disponible")) {
                    cbUnidad.addItem(u);
                }
            }
        }
    }

    private void registrarVenta() {
        try {
            Proyecto p = (Proyecto) cbProyecto.getSelectedItem();
            Cliente c = (Cliente) cbCliente.getSelectedItem();
            Unidad u = (Unidad) cbUnidad.getSelectedItem();
            if (p == null || c == null || u == null) {
                msg("Seleccione proyecto, cliente y unidad disponible.");
                return;
            }
            double inicial = Double.parseDouble(tfInicial.getText());
            int cuotas = Integer.parseInt(tfCuotas.getText());
            double separacion = Double.parseDouble(tfSeparacion.getText());
            double precio = u.calcularPrecio();
            double inicialMin = c.getModalidad().calcularCuotaInicialMinima(precio);
            if (!u.getEstado().equalsIgnoreCase("Disponible")) {
                msg("El departamento " + u.getCodigo() + " de la Torre " + u.getTorre() + " ya fue separado o vendido.");
                return;
            }
            if (cuotas < 1 || cuotas > 24) {
                msg("El número de cuotas debe estar entre 1 y 24.");
                return;
            }
            if (inicial < inicialMin) {
                msg("La cuota inicial mínima para " + c.getModalidad().getNombre() + " es S/ " + String.format("%.2f", inicialMin));
                return;
            }
            double saldo = Math.max(0, precio - inicial);
            double mensual = saldo / cuotas;
            if (mensual > c.getIngresoMensualFamiliar() * 0.30) {
                msg("La cuota mensual (S/ " + String.format("%.2f", mensual) + ") supera el 30% del ingreso familiar.");
                return;
            }
            if (separacion <= 0) {
                msg("El pago de separación debe ser mayor a cero.");
                return;
            }
            Venta v = new Venta(String.format("C-%04d", correlativo++), c, u, precio, inicial, cuotas, separacion);
            ventas[nVentas++] = v;
            actualizarTabla();
            actualizarUnidades();
            msg("Separación registrada. Contrato: " + v.getNumeroContrato() + "; vence el " + v.getVencimientoSeparacion());
        } catch (NumberFormatException ex) {
            msg("Ingrese valores numéricos válidos para cuota inicial, cuotas y separación.");
        }
    }

    private Venta seleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            msg("Seleccione una venta de la tabla.");
            return null;
        }
        return ventas[tabla.convertRowIndexToModel(fila)];
    }

    private void firmar() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        String s = JOptionPane.showInputDialog(this, "Confirmar pago de cuota inicial (S/):", String.valueOf(v.getCuotaInicial()));
        if (s == null) {
            return;
        }
        try {
            if (v.firmarContrato(Double.parseDouble(s))) {
                actualizarTabla();
                actualizarUnidades();
                emitirComprobante(v, v.getCuotaInicial(), "Cuota inicial");
                msg("Contrato firmado. Unidad marcada como Vendida.");
            } else {
                msg("No se pudo firmar: venta terminal o pago inicial insuficiente.");
            }
        } catch (NumberFormatException ex) {
            msg("Monto inválido.");
        }
    }

    private void pagar() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        String n = JOptionPane.showInputDialog(this, "Número de cuota (1-" + v.getCantidadCuotas() + "):");
        if (n == null) {
            return;
        }
        String m = JOptionPane.showInputDialog(this, "Monto de pago (S/):");
        if (m == null) {
            return;
        }
        try {
            if (v.registrarPagoCuota(Integer.parseInt(n), Double.parseDouble(m))) {
                v.actualizarMorosidad(java.time.LocalDate.now());
                actualizarTabla();
                emitirComprobante(v, Double.parseDouble(m), "Pago de cuota " + n);
                msg("Pago registrado.");
            } else {
                msg("Pago no registrado. Revise estado, cuota y monto.");
            }
        } catch (NumberFormatException ex) {
            msg("Datos de pago inválidos.");
        }
    }

    private void desistir() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        if (v.getEstado().equals("Desistida") || v.getEstado().equals("Entregada")) {
            msg("Esta venta ya no puede modificarse.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Desistir la venta y liberar unidad?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            v.desistir("Desistimiento registrado por usuario");
            actualizarTabla();
            actualizarUnidades();
        }
    }

    private void entregar() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        if (gestorAvance == null || ventanaProyectos == null) {
            msg("No se puede validar la entrega: falta vincular el avance real de obra.");
            return;
        }
        Proyecto proyecto = ventanaProyectos.buscarProyectoDeUnidad(v.getUnidad());
        avanceobra.TorreObra torre = proyecto == null ? null : gestorAvance.buscarTorre(proyecto.getCodigo(), v.getUnidad().getTorre());
        boolean torreTerminada = torre != null && torre.estaTerminada();
        if (v.entregar(torreTerminada)) {
            actualizarTabla();
            actualizarUnidades();
            msg("Unidad entregada tras validar el avance real de la torre.");
        } else {
            msg("Entrega rechazada: la torre debe estar registrada y al 100%, el contrato vigente y el saldo en cero.");
        }
    }

    private void verDetalle() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        String texto = "Contrato: " + v.getNumeroContrato() + "\nEstado: " + v.getEstado() + "\nSeparación: " + v.getFechaSeparacion() + "\nVence: " + v.getVencimientoSeparacion() + "\nPrecio: S/ " + v.getPrecioFinal() + "\nSaldo: S/ " + v.getSaldo() + "\n\nCRONOGRAMA\n";
        for (int i = 0; i < v.getCantidadCronograma(); i++) {
            Cuota c = v.getCronograma()[i];
            texto += "Cuota " + c.getNumero() + " - S/ " + String.format("%.2f", c.getMonto()) + " - " + c.getFechaVencimiento() + " - " + (c.isPagada() ? "Pagada" : "Pendiente") + "\n";
        }
        texto += "\nHISTORIAL\n" + v.getHistorial();
        JTextArea area = new JTextArea(texto, 25, 60);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalle de venta", JOptionPane.INFORMATION_MESSAGE);
    }

    public Venta[] getVentas() {
        Venta[] copia = new Venta[nVentas];
        System.arraycopy(ventas, 0, copia, 0, nVentas);
        return copia;
    }
    public int getCantidadVentas() { return nVentas; }
    public Venta buscarContrato(String contrato) {
        for (int i=0; i<nVentas; i++) if (ventas[i].getNumeroContrato().equalsIgnoreCase(contrato)) return ventas[i];
        return null;
    }


    private void emitirComprobante(Venta v, double monto, String concepto) {
        if (gestorComprobantes == null) return;
        Object[] opciones = {"Boleta", "Factura", "No emitir"};
        int eleccion = JOptionPane.showOptionDialog(this, "Emitir comprobante por " + concepto + " (S/ " + String.format("%.2f", monto) + ")?", "Comprobante", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (eleccion < 0 || eleccion == 2) return;
        String tipo = opciones[eleccion].toString(), ruc = "", razon = "";
        if (tipo.equals("Factura")) {
            ruc = JOptionPane.showInputDialog(this, "RUC (11 dígitos):"); if (ruc == null) return;
            razon = JOptionPane.showInputDialog(this, "Razón social:"); if (razon == null) return;
        }
        clientes.Cliente c = v.getCliente();
        comprobantes.Comprobante nuevo = gestorComprobantes.emitir(tipo, v.getNumeroContrato(), c.nombreCompleto(), c.getDni(), monto, ruc, razon);
        if (nuevo == null) JOptionPane.showMessageDialog(this, "No se emitió el comprobante. Verifique RUC y razón social.");
        else JOptionPane.showMessageDialog(this, "Comprobante " + nuevo.getNumero() + " emitido.");
    }

    private void actualizarTabla() {
        modelo.setRowCount(0);
        for (int i = 0; i < nVentas; i++) {
            Venta v = ventas[i];
            modelo.addRow(new Object[]{v.getNumeroContrato(), v.getCliente().nombreCompleto(), v.getUnidad().getCodigo() + " / " + v.getUnidad().getTorre(), v.getUnidad().getTipo(), String.format("S/ %.2f", v.getPrecioFinal()), String.format("S/ %.2f", v.getCuotaInicial()), v.getCantidadCuotas(), v.getEstado(), String.format("S/ %.2f", v.getSaldo())});
        }
    }

    private void msg(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    public static void main(String[] a) {
        SwingUtilities.invokeLater(() -> new VentanaVentas().setVisible(true));
    }
}
