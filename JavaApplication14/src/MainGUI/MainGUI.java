//.
package MainGUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import personal.Empleado;
import personal.GestionEmpleados;
import personal.VentanaEmpleados;
import proyectosdepartamentos.VentanaProyectos;
import clientes.VentanaClientes;
import adicionales.VentanaAdicionales;
import ventas.VentanaVentas;
import pagos.GestorCronograma;
import pagos.VentanaCronograma;
import avanceobra.GestorAvanceObra;
import avanceobra.VentanaAvanceObra;
import avanceobra.VentanaEntrega;
import comprobantes.VentanaComprobantes;
import comprobantes.GestorComprobantes;
import reportes.VentanaReportes;

public class MainGUI extends JFrame implements ActionListener {
    // Las ventanas y sus arreglos se crean una sola vez.
    private GestionEmpleados gestion = new GestionEmpleados();
    private VentanaProyectos proyectos = new VentanaProyectos();
    private VentanaEmpleados personal = new VentanaEmpleados(gestion, proyectos);
    private VentanaClientes clientes = new VentanaClientes();
    private VentanaAdicionales adicionales = new VentanaAdicionales();
    private GestorAvanceObra gestorAvance = new GestorAvanceObra();
    private GestorComprobantes gestorComprobantes = new GestorComprobantes();
    private VentanaVentas ventas = new VentanaVentas(proyectos, clientes, gestorAvance, gestorComprobantes);
    private GestorCronograma gestorPagos = new GestorCronograma(ventas);
    private VentanaCronograma pagos = new VentanaCronograma(gestorPagos);
    private VentanaAvanceObra avance = new VentanaAvanceObra(gestorAvance);
    private VentanaEntrega entrega = new VentanaEntrega(proyectos, ventas, gestorAvance);
    private VentanaComprobantes comprobantes = new VentanaComprobantes(gestorComprobantes);
    private VentanaReportes reportes = new VentanaReportes(proyectos, ventas, gestorAvance);
    private VentanaLogin login;
    private Empleado usuarioActual;

    private JLabel bienvenida = new JLabel("", SwingConstants.CENTER);
    private JMenu mnAdministracion = new JMenu("Administración");
    private JMenu mnVentas = new JMenu("Ventas");
    private JMenu mnObra = new JMenu("Obra");
    private JMenu mnSesion = new JMenu("Sesión");
    private JMenuItem miPersonal = new JMenuItem("Personal");
    private JMenuItem miProyectos = new JMenuItem("Proyectos y departamentos");
    private JMenuItem miAdicionales = new JMenuItem("Adicionales y paquetes");
    private JMenuItem miReportes = new JMenuItem("Reportes");
    private JMenuItem miClientes = new JMenuItem("Clientes");
    private JMenuItem miVentas = new JMenuItem("Separaciones y ventas");
    private JMenuItem miPagos = new JMenuItem("Cronograma de pagos");
    private JMenuItem miComprobantes = new JMenuItem("Comprobantes");
    private JMenuItem miAvance = new JMenuItem("Avance de obra y garantía");
    private JMenuItem miEntrega = new JMenuItem("Entrega de unidades");
    private JMenuItem miCerrar = new JMenuItem("Cerrar sesión");
    private JMenuItem miSalir = new JMenuItem("Salir");

    public MainGUI() {
        adicionales.setProyectos(proyectos);
        ventas.setAdicionales(adicionales);
        clientes.setVentas(ventas);
        proyectos.setFuentes(ventas, adicionales, gestorAvance, gestion);
        setTitle("Constructora - Gestión de condominios");
        setSize(760, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        crearMenu();

        JLabel titulo = new JLabel("Sistema de gestión de condominios", SwingConstants.CENTER);
        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(titulo);
        centro.add(bienvenida);
        add(centro, BorderLayout.CENTER);
        ocultarMenus();
        login = new VentanaLogin(this, gestion);
    }

    private void crearMenu() {
        JMenuBar barra = new JMenuBar();
        mnAdministracion.add(miPersonal);
        mnAdministracion.add(miProyectos);
        mnAdministracion.add(miAdicionales);
        mnAdministracion.add(miReportes);
        mnVentas.add(miClientes);
        mnVentas.add(miVentas);
        mnVentas.add(miPagos);
        mnVentas.add(miComprobantes);
        mnObra.add(miAvance);
        mnObra.add(miEntrega);
        mnSesion.add(miCerrar);
        mnSesion.add(miSalir);

        barra.add(mnAdministracion);
        barra.add(mnVentas);
        barra.add(mnObra);
        barra.add(mnSesion);
        setJMenuBar(barra);

        // Todas las opciones usan el método actionPerformed de esta clase.
        miPersonal.addActionListener(this);
        miProyectos.addActionListener(this);
        miAdicionales.addActionListener(this);
        miReportes.addActionListener(this);
        miClientes.addActionListener(this);
        miVentas.addActionListener(this);
        miPagos.addActionListener(this);
        miComprobantes.addActionListener(this);
        miAvance.addActionListener(this);
        miEntrega.addActionListener(this);
        miCerrar.addActionListener(this);
        miSalir.addActionListener(this);
    }

    private void ocultarMenus() {
        mnAdministracion.setVisible(false);
        mnVentas.setVisible(false);
        mnObra.setVisible(false);
        mnSesion.setVisible(false);
    }

    public void iniciarSesion(Empleado empleado) {
        if (empleado == null) {
            return;
        }
        usuarioActual = empleado;
        cargarPermisos();
        bienvenida.setText("Bienvenido: " + empleado.nombreCompleto() + " | " + empleado.getRol());
        login.setVisible(false);
        setVisible(true);
    }

    private void cargarPermisos() {
        ocultarMenus();
        String rol = usuarioActual.getRol();
        if (rol.equals("Administrador")) {
            mnAdministracion.setVisible(true);
            personal.setUsuarioActual(usuarioActual);
        } else if (rol.equals("Asesor Inmobiliario")) {
            mnVentas.setVisible(true);
            ventas.setAsesor(usuarioActual);
        } else if (rol.equals("Ingeniero Residente")) {
            mnObra.setVisible(true);
            avance.asignarProyecto(usuarioActual.getProyecto(), proyectos, ventas);
            avance.setIngeniero(usuarioActual);
            entrega.setProyectoAsignado(usuarioActual.getProyecto());
        }
        mnSesion.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        if (usuarioActual == null) {
            return;
        }
        String rol = usuarioActual.getRol();
        Object opcion = evt.getSource();

        if (opcion == miCerrar) {
            cerrarSesion();
        } else if (opcion == miSalir) {
            System.exit(0);
        } else if (rol.equals("Administrador")) {
            if (opcion == miPersonal) {
                personal.setVisible(true);
            } else if (opcion == miProyectos) {
                ventas.actualizarEstados();
                proyectos.refrescarUnidades();
                proyectos.setVisible(true);
            } else if (opcion == miAdicionales) {
                ventas.actualizarEstados();
                adicionales.refrescarTablas();
                adicionales.setVisible(true);
            } else if (opcion == miReportes) {
                reportes.actualizarDatos();
                reportes.setVisible(true);
            }
        } else if (rol.equals("Asesor Inmobiliario")) {
            if (opcion == miClientes) {
                clientes.setVisible(true);
            } else if (opcion == miVentas) {
                ventas.actualizarListas();
                ventas.setVisible(true);
            } else if (opcion == miPagos) {
                pagos.setVisible(true);
            } else if (opcion == miComprobantes) {
                comprobantes.actualizarTabla();
                comprobantes.setVisible(true);
            }
        } else if (rol.equals("Ingeniero Residente")) {
            if (opcion == miAvance) {
                avance.asignarProyecto(usuarioActual.getProyecto(), proyectos, ventas);
                avance.setVisible(true);
            } else if (opcion == miEntrega) {
                entrega.actualizarTabla();
                entrega.setVisible(true);
            }
        }
    }

    private void cerrarSesion() {
        // Ocultar, no crear de nuevo: así se conservan los datos registrados.
        proyectos.setVisible(false);
        personal.setVisible(false);
        clientes.setVisible(false);
        adicionales.setVisible(false);
        ventas.setVisible(false);
        pagos.setVisible(false);
        avance.setVisible(false);
        entrega.setVisible(false);
        comprobantes.setVisible(false);
        reportes.setVisible(false);
        usuarioActual = null;
        ventas.setAsesor(null);
        personal.setUsuarioActual(null);
        avance.setIngeniero(null);
        ocultarMenus();
        bienvenida.setText("");
        setVisible(false);
        login.limpiarCampos();
        login.setVisible(true);
    }

    public static void main(String[] args) {
        // Swing inicia sus ventanas en el hilo de eventos, como en NetBeans.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainGUI principal = new MainGUI();
                principal.login.setVisible(true);
            }
        });
    }
}
