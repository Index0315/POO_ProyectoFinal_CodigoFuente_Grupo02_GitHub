package MainGUI;

import javax.swing.*;
import java.awt.*;
import proyectosdepartamentos.VentanaProyectos;
import clientes.VentanaClientes;
import adicionales.VentanaAdicionales;
import ventas.VentanaVentas;
import pagos.GestorCronograma;
import pagos.VentanaCronograma;
import avanceobra.GestorAvanceObra;
import avanceobra.VentanaAvanceObra;
import comprobantes.VentanaComprobantes;
import comprobantes.GestorComprobantes;
import reportes.VentanaReportes;

/**
 * Ventana principal: crea los módulos una sola vez y los mantiene
 * reutilizables.
 */
public class MainGUI extends JFrame {

    private VentanaProyectos proyectos = new VentanaProyectos();
    private VentanaClientes clientes = new VentanaClientes();
    private VentanaAdicionales adicionales = new VentanaAdicionales();
    private GestorAvanceObra gestorAvance = new GestorAvanceObra();
    private GestorComprobantes gestorComprobantes = new GestorComprobantes();
    private VentanaVentas ventas = new VentanaVentas(proyectos, clientes, gestorAvance, gestorComprobantes);
    private GestorCronograma gestorPagos = new GestorCronograma(ventas);
    private VentanaCronograma pagos = new VentanaCronograma(gestorPagos);
    private VentanaAvanceObra avance = new VentanaAvanceObra(gestorAvance);
    private VentanaComprobantes comprobantes = new VentanaComprobantes(gestorComprobantes);
    private VentanaReportes reportes = new VentanaReportes(proyectos, ventas, gestorAvance);

    public MainGUI() {
        setTitle("Constructora - Gestión de condominios");
        setSize(600, 440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("SISTEMA DE GESTIÓN DE CONDOMINIOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);
        JPanel botones = new JPanel(new GridLayout(4, 2, 10, 10));
        botones.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        agregarBoton(botones, "Proyectos y departamentos", proyectos);
        agregarBoton(botones, "Clientes", clientes);
        agregarBoton(botones, "Adicionales y paquetes", adicionales);
        agregarBoton(botones, "Separaciones y ventas", ventas);
        agregarBoton(botones, "Cronograma de pagos", pagos);
        agregarBoton(botones, "Avance de obra", avance);
        agregarBoton(botones, "Comprobantes", comprobantes);
        agregarBoton(botones, "Reportes", reportes);
        add(botones, BorderLayout.CENTER);
    }

    private void agregarBoton(JPanel panel, String texto, JFrame ventana) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.PLAIN, 14));
        boton.addActionListener(e -> {
            if (ventana == ventas) {
                ventas.actualizarListas();
            }
            if (ventana == comprobantes) {
                comprobantes.actualizarTabla();
            }
            if (ventana == reportes) {
                reportes.actualizarDatos();
            }
            ventana.setVisible(true);
            ventana.setState(JFrame.NORMAL);
            ventana.toFront();
        });
        panel.add(boton);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}
