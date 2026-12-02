package ventas;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import utilitario.Validaciones;
import clientes.*;
import adicionales.*;
import personal.Empleado;
import proyectosdepartamentos.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaVentas extends JFrame {

    private proyectosdepartamentos.VentanaProyectos ventanaProyectos;
    private clientes.VentanaClientes ventanaClientes;
    private avanceobra.GestorAvanceObra gestorAvance;
    private comprobantes.GestorComprobantes gestorComprobantes;
    private VentanaAdicionales fuenteAdicionales;
    private Empleado asesor;
    private JTextField tfBanco = new JTextField("0", 8);

    public void setAdicionales(VentanaAdicionales adicionales) {
        fuenteAdicionales = adicionales;
    }
    public void setAsesor(Empleado asesor) {
        this.asesor = asesor;
    }

    private Venta[] ventas = new Venta[200];
    private int nVentas = 0;
    private int correlativo = 1;
    private JComboBox<Proyecto> cbProyecto = new JComboBox<>();
    private JComboBox<Cliente> cbCliente = new JComboBox<>();
    private JComboBox<Unidad> cbUnidad = new JComboBox<>();
    private JTextField tfInicial = new JTextField("0", 8), tfCuotas = new JTextField("12", 5), tfSeparacion = new JTextField("500", 7);
    private DefaultTableModel modelo = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Unidad/Torre", "Tipo", "Precio", "Inicial", "Cuotas", "Estado", "Saldo"}, 0) {
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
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

    public void actualizarEstados() {
        for (int i = 0; i < nVentas; i++) {
            ventas[i].actualizarMorosidad(java.time.LocalDate.now());
        }
        actualizarTabla();
    }

    public boolean clienteEnVenta(Cliente cliente) {
        for (int i = 0; i < nVentas; i++) {
            Venta v = ventas[i];
            if (v.getCliente() == cliente) {
                return true;
            }
            if (v.getDetalle() != null && v.getDetalle().contieneCliente(cliente)) {
                return true;
            }
        }
        return false;
    }

    public boolean proyectoEnVenta(String codigo) {
        for (int i = 0; i < nVentas; i++) {
            if (ventas[i].getCodigoProyecto().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    public boolean unidadEnVenta(Unidad unidad) {
        for (int i = 0; i < nVentas; i++) {
            if (ventas[i].getUnidad() == unidad) {
                return true;
            }
        }
        return false;
    }

    public void actualizarListas() {
        actualizarEstados();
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
        cbProyecto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarUnidades();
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
        top.add(new JLabel("Desembolso del banco previsto (0 para contado):"));
        top.add(tfBanco);
        JButton registrar = new JButton("Registrar separación"), firmar = new JButton("Firmar contrato"), pagar = new JButton("Registrar pago de cuota"), desistir = new JButton("Desistir"), cronograma = new JButton("Ver cronograma / historial"), banco = new JButton("Registrar desembolso");
        JPanel acciones = new JPanel(new GridLayout(2, 3, 6, 6));
        for (JButton b : new JButton[]{registrar, firmar, pagar, desistir, cronograma, banco}) {
            acciones.add(b);
        }
        registrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarVenta();
            }
        });
        firmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                firmar();
            }
        });
        pagar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pagar();
            }
        });
        desistir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                desistir();
            }
        });
        cronograma.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verDetalle();
            }
        });
        banco.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                desembolso();
            }
        });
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

    private DetalleVenta elegirDetalle(Proyecto proyecto, Cliente titular) {
        Cliente[] todos = ventanaClientes.getClientes();
        JList<Cliente> copropietarios = new JList<>(todos);
        Adicional[] extras = new Adicional[0];
        PaquetePromocional[] paquetes = new PaquetePromocional[0];
        if (fuenteAdicionales != null) {
            extras = fuenteAdicionales.getAdicionales(proyecto.getCodigo());
            paquetes = fuenteAdicionales.getPaquetes(proyecto.getCodigo());
        }
        JList<Adicional> listaExtras = new JList<>(extras);
        JList<PaquetePromocional> listaPaquetes = new JList<>(paquetes);
        copropietarios.setVisibleRowCount(4);
        listaExtras.setVisibleRowCount(4);
        listaPaquetes.setVisibleRowCount(4);
        Object[] campos = {"Copropietarios registrados (no seleccionar al titular)", new JScrollPane(copropietarios),
            "Adicionales (Ctrl para seleccionar varios)", new JScrollPane(listaExtras),
            "Paquetes (Ctrl para seleccionar varios)", new JScrollPane(listaPaquetes)};
        if (JOptionPane.showConfirmDialog(this, campos, "Detalle opcional de venta",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        int[] indices = copropietarios.getSelectedIndices();
        Cliente[] elegidos = new Cliente[indices.length];
        for (int i = 0; i < indices.length; i++) {
            elegidos[i] = todos[indices[i]];
            if (elegidos[i] == titular) { msg("El titular no puede ser copropietario."); return null; }
        }
        indices = listaExtras.getSelectedIndices();
        Adicional[] seleccionExtras = new Adicional[indices.length];
        for (int i = 0; i < indices.length; i++) seleccionExtras[i] = extras[indices[i]];
        indices = listaPaquetes.getSelectedIndices();
        PaquetePromocional[] seleccionPaquetes = new PaquetePromocional[indices.length];
        for (int i = 0; i < indices.length; i++) seleccionPaquetes[i] = paquetes[indices[i]];
        return new DetalleVenta(elegidos, seleccionExtras, seleccionPaquetes);
    }

    private void registrarVenta() {
        try {
            if (asesor == null) {
                msg("Inicie sesión como asesor.");
                return;
            }
            actualizarEstados();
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
            double banco = Double.parseDouble(tfBanco.getText());
            if (nVentas == ventas.length) {
                msg("Se alcanzo el limite de ventas.");
                return;
            }
            DetalleVenta detalle = elegirDetalle(p, c);
            if (detalle == null) return;
            String errorStock = detalle.validarStock();
            if (!errorStock.isEmpty()) { msg(errorStock); return; }
            double precioUnidad = u.calcularPrecio();
            double precioBase = precioUnidad + detalle.getPrecioAdicionales() + detalle.getPrecioPaquetes();
            if (!Double.isFinite(precioBase) || precioBase <= 0) {
                msg("El precio calculado no es válido.");
                return;
            }
            double descuento = c.getModalidad().calcularDescuento(precioBase);
            if (c.getModalidad() instanceof CreditoMivivienda) {
                descuento = Math.min(precioUnidad, c.getModalidad().calcularDescuento(precioUnidad));
            }
            double precio = Math.round(Math.max(0, precioBase - descuento) * 100) / 100.0;
            if (!Validaciones.montoValido(precio) || precio <= 0) {
                msg("El precio final debe ser mayor que cero y válido.");
                return;
            }
            double inicialMin = Math.round(c.getModalidad().calcularCuotaInicialMinima(precioBase) * 100) / 100.0;
            if (!Validaciones.montoValido(inicial) || !Validaciones.montoValido(separacion)
                    || inicial < 0 || inicial > precio || separacion <= 0 || separacion > inicial) {
                msg("Los pagos deben ser válidos, con hasta dos decimales, y la separación no debe superar la inicial.");
                return;
            }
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
            if (!Validaciones.montoValido(banco) || banco > Math.round((precio - inicial) * 100) / 100.0
                    || (c.getModalidad() instanceof Contado && banco != 0)) {
                msg("El desembolso previsto debe estar entre cero y el saldo, y ser cero para contado.");
                return;
            }
            double saldo = Math.max(0, Math.round((precio - inicial - banco) * 100) / 100.0);
            double mensual = Math.floor(saldo * 100 / cuotas) / 100.0;
            double ultima = Math.round((saldo - mensual * (cuotas - 1)) * 100) / 100.0;
            if (Math.max(mensual, ultima) > c.getIngresoMensualFamiliar() * 0.30) {
                msg("La cuota mensual (S/ " + String.format("%.2f", Math.max(mensual, ultima)) + ") supera el 30% del ingreso familiar.");
                return;
            }
            if (separacion <= 0) {
                msg("El pago de separación debe ser mayor a cero.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Precio de unidad: S/ " + precioUnidad
                    + "\nAdicionales: S/ " + detalle.getPrecioAdicionales()
                    + "\nPaquetes: S/ " + detalle.getPrecioPaquetes()
                    + "\nDescuento o bono: S/ " + descuento + "\nPrecio final: S/ " + precio
                    + "\nCuota mensual directa: S/ " + mensual,
                    "Confirmar separacion", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            Venta v = new Venta(String.format("C-%04d", correlativo++), c, u, precio, inicial, cuotas, separacion, banco);
            v.setDetalle(detalle);
            // El bono se aplica a la unidad; el descuento al contado se reparte proporcionalmente.
            if (c.getModalidad() instanceof CreditoMivivienda) {
                v.setDesglose(precioUnidad - descuento, detalle.getPrecioAdicionales(), detalle.getPrecioPaquetes());
            } else {
                double factor = precio / precioBase;
                v.setDesglose(precioUnidad * factor, detalle.getPrecioAdicionales() * factor, detalle.getPrecioPaquetes() * factor);
            }
            v.setAsesor(asesor);
            v.setCodigoProyecto(p.getCodigo());
            detalle.reservar();
            ventas[nVentas] = v;
            nVentas++;
            actualizarTabla();
            actualizarUnidades();
            emitirComprobante(v, separacion, "Separación");
            msg("Separación registrada. Contrato: " + v.getNumeroContrato() + "; vence el " + v.getVencimientoSeparacion());
        } catch (NumberFormatException ex) {
            msg("Ingrese valores numéricos válidos para cuota inicial, cuotas y separación.");
        } catch (IllegalArgumentException ex) {
            msg(ex.getMessage());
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
        String s = JOptionPane.showInputDialog(this, "Confirmar pago restante de cuota inicial (S/):", String.valueOf(v.getCuotaInicial() - v.getPagoSeparacion()));
        if (s == null) {
            return;
        }
        try {
            double monto = Double.parseDouble(s);
            if (v.firmarContrato(monto)) {
                actualizarTabla();
                actualizarUnidades();
                if (monto > 0) emitirComprobante(v, monto, "Cuota inicial");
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
            int numero = Integer.parseInt(n);
            double capital = Double.parseDouble(m);
            if (!confirmarPago(v, numero, capital)) return;
            if (v.registrarPagoCuota(numero, capital)) {
                v.actualizarMorosidad(java.time.LocalDate.now());
                actualizarTabla();
                emitirComprobante(v, capital, v.getInteresUltimoPago(), "Pago de cuota " + n);
                msg("Pago registrado.");
            } else {
                msg("Pago no registrado. Revise estado, cuota y monto.");
            }
        } catch (NumberFormatException ex) {
            msg("Datos de pago inválidos.");
        }
    }

    public boolean confirmarPago(Venta v, int numero, double capital) {
        if (v == null || !v.puedePagarCuota(numero, capital)) {
            msg("Revise el contrato, numero de cuota y monto.");
            return false;
        }
        double interes = v.getCronograma()[numero - 1].calcularInteres(java.time.LocalDate.now());
        double igv = Math.round(capital * 0.50 * 0.18 * 100) / 100.0;
        return JOptionPane.showConfirmDialog(this, String.format("Capital: S/ %.2f\nInteres: S/ %.2f\nIGV: S/ %.2f\nTotal a cobrar: S/ %.2f", capital, interes, igv, capital + interes + igv), "Confirmar pago", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void desistir() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        if (!v.getEstado().equals("Separada")) {
            msg("Solo se puede desistir una separacion sin contrato firmado.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Desistir la venta y liberar unidad?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            v.desistir("Desistimiento registrado por usuario");
            actualizarTabla();
            actualizarUnidades();
        }
    }

    private void desembolso() {
        Venta v = seleccion();
        if (v == null) return;
        if (JOptionPane.showConfirmDialog(this, "Confirmar desembolso por S/ " + v.getMontoBanco(),
                "Desembolso", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (v.registrarDesembolso()) {
            actualizarTabla();
            emitirComprobante(v, v.getMontoBanco(), "Desembolso del banco");
            msg("Desembolso registrado.");
        } else msg("No corresponde un desembolso pendiente a esta venta.");
    }

    private void verDetalle() {
        Venta v = seleccion();
        if (v == null) {
            return;
        }
        String cuenta = String.format("Precio neto: S/ %.2f\nIGV total: S/ %.2f\nPrecio con IGV: S/ %.2f\nCapital pagado: S/ %.2f\nCapital pendiente: S/ %.2f\nInteres moratorio pendiente: S/ %.2f\nCuotas vencidas: %d\n\n", v.getPrecioFinal(), v.getPrecioFinal() * 0.09, v.getPrecioFinal() * 1.09, v.totalCapitalPagado(), v.getSaldo(), v.interesPendiente(), v.contarCuotasVencidas(java.time.LocalDate.now()));
        String texto = cuenta + "Contrato: " + v.getNumeroContrato() + "\nEstado: " + v.getEstado() + "\nSeparación: " + v.getFechaSeparacion() + "\nVence: " + v.getVencimientoSeparacion() + "\nPrecio: S/ " + v.getPrecioFinal() + "\nSaldo: S/ " + v.getSaldo() + "\n\nCRONOGRAMA\n";
        for (int i = 0; i < v.getCantidadCronograma(); i++) {
            Cuota c = v.getCronograma()[i];
            String estadoCuota = "Pendiente";
            if (c.isPagada()) {
                estadoCuota = "Pagada";
            }
            if (v.getEstado().equals("Desistida")) {
                estadoCuota = "Cancelada";
            }
            texto += "Cuota " + c.getNumero() + " - S/ " + String.format("%.2f", c.getMonto())
                    + " - " + c.getFechaVencimiento() + " - " + estadoCuota + "\n";
        }
        if (v.getDetalle() != null) texto += "\n" + v.getDetalle().resumen();
        texto += "\nBanco previsto: S/ " + v.getMontoBanco() + " | Desembolsado: " + v.isBancoPagado();
        texto += "\nHISTORIAL\n" + v.getHistorial();
        JTextArea area = new JTextArea(texto, 25, 60);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalle de venta", JOptionPane.INFORMATION_MESSAGE);
    }

    public Venta[] getVentas() {
        Venta[] copia = new Venta[nVentas];
        for (int i = 0; i < nVentas; i++) {
            copia[i] = ventas[i];
        }
        return copia;
    }
    public int getCantidadVentas() {
        return nVentas;
    }
    public Venta buscarContrato(String contrato) {
        for (int i = 0; i < nVentas; i++) {
            if (ventas[i].getNumeroContrato().equalsIgnoreCase(contrato)) {
                return ventas[i];
            }
        }
        return null;
    }


    public void emitirComprobante(Venta v, double monto, String concepto) {
        emitirComprobante(v, monto, 0, concepto);
    }

    public void emitirComprobante(Venta v, double monto, double interes, String concepto) {
        if (gestorComprobantes == null) return;
        Object[] opciones = {"Boleta", "Factura"};
        int eleccion = JOptionPane.showOptionDialog(this, "Comprobante por " + concepto
                + " (S/ " + String.format("%.2f", monto) + "). Cerrar genera Boleta.",
                "Comprobante", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        String tipo = "Boleta", ruc = "", razon = "";
        if (eleccion == 1) {
            while (true) {
                ruc = JOptionPane.showInputDialog(this, "RUC (11 digitos). Cancelar genera Boleta:");
                if (ruc == null) break;
                razon = JOptionPane.showInputDialog(this, "Razon social. Cancelar genera Boleta:");
                if (razon == null) break;
                if (Validaciones.tieneDigitos(ruc, 11) && !razon.trim().isEmpty()) {
                    tipo = "Factura";
                    break;
                }
                msg("Ingrese RUC y razon social validos.");
            }
        }
        if (tipo.equals("Boleta")) { ruc = ""; razon = ""; }
        clientes.Cliente c = v.getCliente();
        comprobantes.Comprobante nuevo = gestorComprobantes.emitir(tipo, v.getNumeroContrato(), c.nombreCompleto(), c.getDni(), monto, interes, ruc, razon);
        if (nuevo == null) JOptionPane.showMessageDialog(this, "No se emitió el comprobante. Verifique RUC y razón social.");
        else JOptionPane.showMessageDialog(this, "Comprobante " + nuevo.getNumero() + " emitido.");
    }

    public void actualizarTabla() {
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
        MainGUI.MainGUI.main(a);
    }
}