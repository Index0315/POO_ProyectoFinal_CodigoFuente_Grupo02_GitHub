package interfaz;

import gestion.Sistema;
import modelo.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FrmPrincipal extends JFrame {

    private Sistema s;
    private JTabbedPane tabs = new JTabbedPane();

    public FrmPrincipal(Sistema s) {
        this.s = s;
        setTitle("Sistema de Gestión Inmobiliaria");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Estilo.AZUL);
        JLabel brand = new JLabel("  CONSTRUCTORA  |  Gestión inmobiliaria");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", 1, 18));
        top.add(brand, BorderLayout.WEST);
        JLabel who = new JLabel(s.getUsuarioActual().getNombreCompleto() + "  (" + s.getUsuarioActual().getRol() + ")  ");
        who.setForeground(Color.WHITE);
        top.add(who, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        String rol = s.getUsuarioActual().getRol();
        if (rol.equals("Administrador")) {
            tabs.addTab("Empleados", panelEmpleados());
            tabs.addTab("Proyectos", panelProyectos());
            tabs.addTab("Clientes", panelClientes());
            tabs.addTab("Adicionales", panelAdicionales());
            tabs.addTab("Reportes", panelReportes());
        }
        if (rol.equals("Asesor")) {
            tabs.addTab("Clientes", panelClientes());
            tabs.addTab("Ventas", panelVentas());
            tabs.addTab("Pagos", panelPagos());
            tabs.addTab("Estado de cuenta", panelReportes());
        }
        if (rol.equals("Ingeniero Residente")) {
            tabs.addTab("Avance de obra", panelObra());
            tabs.addTab("Postventa", panelPostventa());
        }
        add(tabs, BorderLayout.CENTER);

        tabs.addChangeListener(e -> {
            int indice = tabs.getSelectedIndex();

            if (indice >= 0) {
                String titulo = tabs.getTitleAt(indice);

                if (titulo.equals("Reportes") || titulo.equals("Estado de cuenta")) {
                    actualizarResumen();
                }
            }
        });

    }

    private JPanel base(String title) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        p.add(Estilo.titulo(title), BorderLayout.NORTH);
        return p;
    }

    private DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel panelEmpleados() {
        JPanel p = base("Gestión de personal");
        DefaultTableModel m = model("DNI", "Nombres", "Apellidos", "Usuario", "Rol");
        JTable t = new JTable(m);
        refreshEmp(m);
        JButton add = Estilo.boton("＋ Registrar empleado");
        add.addActionListener(e -> {
            JTextField dni = new JTextField(), nom = new JTextField(), ape = new JTextField(), usr = new JTextField(), pwd = new JTextField();
            JComboBox<String> rol = new JComboBox<>(new String[]{"Administrador", "Asesor", "Ingeniero"});
            Object[] f = {"DNI", dni, "Nombres", nom, "Apellidos", ape, "Usuario", usr, "Contraseña", pwd, "Rol", rol};
            if (JOptionPane.showConfirmDialog(this, f, "Nuevo empleado", 2) == 0) {
                Empleado x;
                if (rol.getSelectedIndex() == 0) {
                    x = new Administrador(dni.getText(), nom.getText(), ape.getText(), usr.getText(), pwd.getText());
                } else if (rol.getSelectedIndex() == 1) {
                    x = new AsesorInmobiliario(dni.getText(), nom.getText(), ape.getText(), usr.getText(), pwd.getText(), 0.03);
                } else {
                    x = new IngenieroResidente(dni.getText(), nom.getText(), ape.getText(), usr.getText(), pwd.getText(), "CIP-PENDIENTE", null);
                }
                if (!s.agregarEmpleado(x)) {
                    error("DNI o usuario duplicado / capacidad agotada");
                }
                refreshEmp(m);
            }
        });
        p.add(new JScrollPane(t));
        p.add(add, BorderLayout.SOUTH);
        return p;
    }

    private void refreshEmp(DefaultTableModel m) {
        m.setRowCount(0);
        for (int i = 0; i < s.nEmpleados; i++) {
            Empleado x = s.empleados[i];
            m.addRow(new Object[]{x.getDni(), x.getNombres(), x.getApellidos(), x.getUsuario(), x.getRol()});
        }
    }

    private JPanel panelClientes() {
        JPanel p = base("Gestión de clientes");
        DefaultTableModel m = model("DNI", "Nombres", "Apellidos", "Teléfono", "Correo", "Ingreso mensual");
        JTable t = new JTable(m);
        refreshCli(m);
        JButton add = Estilo.boton("＋ Registrar cliente");
        add.addActionListener(e -> {
            JTextField dni = new JTextField(), nom = new JTextField(), ape = new JTextField(), tel = new JTextField(), mail = new JTextField(), ing = new JTextField();
            Object[] f = {"DNI", dni, "Nombres", nom, "Apellidos", ape, "Teléfono", tel, "Correo", mail, "Ingreso familiar mensual", ing};
            if (JOptionPane.showConfirmDialog(this, f, "Nuevo cliente", 2) == 0)try {
                Cliente c = new Cliente(dni.getText(), nom.getText(), ape.getText(), tel.getText(), mail.getText(), "", Double.parseDouble(ing.getText()));
                if (!s.agregarCliente(c)) {
                    error("DNI duplicado o capacidad agotada");
                }
                refreshCli(m);
            } catch (Exception ex) {
                error("Verifique los datos ingresados");
            }
        });
        p.add(new JScrollPane(t));
        p.add(add, BorderLayout.SOUTH);
        return p;
    }

    private void refreshCli(DefaultTableModel m) {
        m.setRowCount(0);
        for (int i = 0; i < s.nClientes; i++) {
            Cliente c = s.clientes[i];
            m.addRow(new Object[]{c.getDni(), c.getNombres(), c.getApellidos(), c.getTelefono(), c.getCorreo(), c.getIngresoFamiliar()});
        }
    }

    private JPanel panelProyectos() {
        JPanel p = base("Proyectos inmobiliarios");
        DefaultTableModel m = model("Código", "Nombre", "Dirección", "Torres registradas");
        JTable t = new JTable(m);
        refreshProy(m);
        JButton add = Estilo.boton("＋ Registrar proyecto");
        add.addActionListener(e -> {
            JTextField cod = new JTextField(), nom = new JTextField(), dir = new JTextField(), desc = new JTextField();
            Object[] f = {"Código", cod, "Nombre", nom, "Dirección", dir, "Descripción", desc};
            if (JOptionPane.showConfirmDialog(this, f, "Nuevo proyecto", 2) == 0) {
                Proyecto pr = new Proyecto(cod.getText(), nom.getText(), dir.getText(), desc.getText(), 20);
                if (!s.agregarProyecto(pr)) {
                    error("Código duplicado o capacidad agotada");
                }
                refreshProy(m);
            }
        });
        p.add(new JScrollPane(t));
        p.add(add, BorderLayout.SOUTH);
        return p;
    }

    private void refreshProy(DefaultTableModel m) {
        m.setRowCount(0);
        for (int i = 0; i < s.nProyectos; i++) {
            m.addRow(new Object[]{s.proyectos[i].getCodigo(), s.proyectos[i].getNombre(), s.proyectos[i].getDireccion(), s.proyectos[i].getCantidadTorres()});
        }
    }

    private JPanel panelAdicionales() {
        JPanel p = base("Adicionales y paquetes");
        DefaultTableModel m = model("Código", "Nombre", "Precio", "Stock", "Proyecto");
        for (int i = 0; i < s.nAdicionales; i++) {
            Adicional a = s.adicionales[i];
            m.addRow(new Object[]{a.getCodigo(), a.getNombre(), a.getPrecio(), a.getStock(), a.getProyecto() == null ? "-" : a.getProyecto().getNombre()});
        }
        JTable t = new JTable(m);
        JButton add = Estilo.boton("＋ Registrar adicional");
        add.addActionListener(e -> {
            JTextField c = new JTextField(), n = new JTextField(), d = new JTextField(), pr = new JTextField(), st = new JTextField();
            Object[] f = {"Código", c, "Nombre", n, "Descripción", d, "Precio", pr, "Stock", st};
            if (JOptionPane.showConfirmDialog(this, f, "Nuevo adicional", 2) == 0)try {
                Adicional a = new Adicional(c.getText(), n.getText(), d.getText(), Double.parseDouble(pr.getText()), Integer.parseInt(st.getText()), null);
                if (s.agregarAdicional(a)) {
                    m.addRow(new Object[]{c.getText(), n.getText(), pr.getText(), st.getText(), "-"});
                } else {
                    error("No se pudo registrar");
                }
            } catch (Exception ex) {
                error("Precio o stock inválido");
            }
        });
        p.add(new JScrollPane(t));
        p.add(add, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelVentas() {
        JPanel p = base("Ventas y separaciones");
        JLabel info = new JLabel("<html>Para registrar una venta, primero deben existir cliente, proyecto, torre y unidad.<br>La operación completa se valida en Sistema.registrarVenta(...).<br>Ventas registradas: " + s.nVentas + "</html>");
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    private JPanel panelPagos() {
        JPanel p = base("Pagos y cronogramas");
        DefaultTableModel m = model("Código", "Contrato", "Monto", "Fecha", "Medio");
        for (int i = 0; i < s.nPagos; i++) {
            Pago x = s.pagos[i];
            m.addRow(new Object[]{x.getCodigo(), x.getVenta().getCodigoContrato(), x.getMonto(), x.getFecha(), x.getMedioPago()});
        }
        p.add(new JScrollPane(new JTable(m)));
        return p;
    }

    private JPanel panelObra() {
        JPanel p = base("Avance de obra");
        JTextArea a = new JTextArea("El ingeniero puede actualizar partidas mediante Torre.agregarPartida() y PartidaObra.actualizarAvance().\nEl avance ponderado se consulta con Torre.calcularAvance().");
        a.setEditable(false);
        p.add(new JScrollPane(a));
        return p;
    }

    private JPanel panelPostventa() {
        JPanel p = base("Observaciones de postventa");
        DefaultTableModel m = model("Código", "Descripción", "Estado", "Responsable");
        for (int i = 0; i < s.nObservaciones; i++) {
            ObservacionPostventa o = s.observaciones[i];
            m.addRow(new Object[]{o.getCodigo(), o.getDescripcion(), o.getEstado(), o.getResponsable()});
        }
        p.add(new JScrollPane(new JTable(m)));
        return p;
    }

    private JLabel lblEmpleados;
    private JLabel lblClientes;
    private JLabel lblProyectos;
    private JLabel lblAdicionales;
    private JLabel lblVentas;
    private JLabel lblPagos;
    private JLabel lblDisponibles;
    private JLabel lblSeparadas;
    private JLabel lblVendidas;
    private JLabel lblEntregadas;

    private JPanel panelReportes() {

        JPanel p = base("Resumen general del sistema");

        JPanel contenido = new JPanel(
                new GridLayout(0, 2, 15, 15)
        );

        lblEmpleados = new JLabel();
        lblClientes = new JLabel();
        lblProyectos = new JLabel();
        lblAdicionales = new JLabel();
        lblVentas = new JLabel();
        lblPagos = new JLabel();

        lblDisponibles = new JLabel();
        lblSeparadas = new JLabel();
        lblVendidas = new JLabel();
        lblEntregadas = new JLabel();

        contenido.add(lblEmpleados);
        contenido.add(lblClientes);

        contenido.add(lblProyectos);
        contenido.add(lblAdicionales);

        contenido.add(lblVentas);
        contenido.add(lblPagos);

        contenido.add(lblDisponibles);
        contenido.add(lblSeparadas);

        contenido.add(lblVendidas);
        contenido.add(lblEntregadas);

        p.add(contenido, BorderLayout.CENTER);

        actualizarResumen();

        return p;
    }

    private void actualizarResumen() {

        lblEmpleados.setText(
                "Empleados registrados: " + s.nEmpleados
        );

        lblClientes.setText(
                "Clientes registrados: " + s.nClientes
        );

        lblProyectos.setText(
                "Proyectos registrados: " + s.nProyectos
        );

        lblAdicionales.setText(
                "Adicionales registrados: " + s.nAdicionales
        );

        lblVentas.setText(
                "Ventas registradas: " + s.nVentas
        );

        lblPagos.setText(
                "Pagos registrados: " + s.nPagos
        );

        lblDisponibles.setText(
                "Unidades disponibles: "
                + s.contarUnidades(EstadoUnidad.DISPONIBLE)
        );

        lblSeparadas.setText(
                "Unidades separadas: "
                + s.contarUnidades(EstadoUnidad.SEPARADA)
        );

        lblVendidas.setText(
                "Unidades vendidas: "
                + s.contarUnidades(EstadoUnidad.VENDIDA)
        );

        lblEntregadas.setText(
                "Unidades entregadas: "
                + s.contarUnidades(EstadoUnidad.ENTREGADA)
        );
    }

    private void error(String s) {
        JOptionPane.showMessageDialog(this, s, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
