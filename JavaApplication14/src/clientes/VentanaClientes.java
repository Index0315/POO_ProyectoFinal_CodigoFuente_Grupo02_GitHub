package clientes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import utilitario.Validaciones;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaClientes extends JFrame {

    private Cliente[] clientes = new Cliente[100];
    private int cantidad = 0;
    private JTextField txtBuscar = new JTextField(18);
    private DefaultTableModel modelo;
    private JTable tabla;
    private ventas.VentanaVentas ventas;

    public void setVentas(ventas.VentanaVentas ventas) {
        this.ventas = ventas;
    }

    public VentanaClientes() {
        setTitle("Gestión de Clientes");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        construirInterfaz();
        actualizarTabla("");
    }

    private void construirInterfaz() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        superior.add(new JLabel("Buscar por DNI, nombre o apellido:"));
        superior.add(txtBuscar);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrar = new JButton("Mostrar todos");
        superior.add(btnBuscar);
        superior.add(btnMostrar);
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTabla(txtBuscar.getText().trim());
            }
        });
        btnMostrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtBuscar.setText("");
                actualizarTabla("");
            }
        });

        modelo = new DefaultTableModel(new Object[]{"DNI", "Nombres", "Apellidos", "Estado civil", "Cónyuge", "Teléfono", "Correo", "Ingreso familiar", "Modalidad"}, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {80, 120, 120, 90, 120, 100, 170, 110, 160};
        for (int i = 0; i < widths.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(tabla);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnRegistrar = new JButton("Registrar cliente");
        JButton btnEditar = new JButton("Modificar seleccionado");
        JButton btnEliminar = new JButton("Eliminar seleccionado");
        JButton btnDetalle = new JButton("Ver condiciones de compra");
        botones.add(btnRegistrar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnDetalle);
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                formulario(null);
            }
        });
        btnEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Cliente c = seleccionado();
                if (c != null) {
                    formulario(c);
                }
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSeleccionado();
            }
        });
        btnDetalle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarCondiciones();
            }
        });

        panel.add(superior, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        setContentPane(panel);
    }

    public Cliente[] getClientes() {
        Cliente[] copia = new Cliente[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = clientes[i];
        }
        return copia;
    }

    public int getCantidadClientes() {
        return cantidad;
    }

    private Cliente seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla.");
            return null;
        }
        String dni = (String) modelo.getValueAt(fila, 0);
        return buscarDni(dni);
    }

    private Cliente buscarDni(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (clientes[i].getDni().equals(dni)) {
                return clientes[i];
            }
        }
        return null;
    }

    private void formulario(Cliente existente) {
        JTextField dni = new JTextField("");
        JTextField nombres = new JTextField("");
        JTextField apellidos = new JTextField("");
        JComboBox<String> estado = new JComboBox<>(new String[]{"Soltero", "Casado", "Conviviente", "Divorciado", "Viudo"});
        if (existente != null) {
            estado.setSelectedItem(existente.getEstadoCivil());
        }
        JTextField nomConyuge = new JTextField("");
        JTextField dniConyuge = new JTextField("");
        JTextField telefono = new JTextField("");
        JTextField correo = new JTextField("");
        JTextField ingreso = new JTextField("");
        JComboBox<String> modalidad = new JComboBox<>(new String[]{"Contado", "Crédito Hipotecario", "Crédito Mivivienda"});
        if (existente != null) {
            modalidad.setSelectedItem(existente.getModalidad().getNombre());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 5));
        form.add(new JLabel("DNI (8 dígitos)*"));
        form.add(dni);
        form.add(new JLabel("Nombres*"));
        form.add(nombres);
        form.add(new JLabel("Apellidos*"));
        form.add(apellidos);
        form.add(new JLabel("Estado civil*"));
        form.add(estado);
        form.add(new JLabel("Nombres del cónyuge"));
        form.add(nomConyuge);
        form.add(new JLabel("DNI del cónyuge"));
        form.add(dniConyuge);
        form.add(new JLabel("Teléfono*"));
        form.add(telefono);
        form.add(new JLabel("Correo electrónico*"));
        form.add(correo);
        form.add(new JLabel("Ingreso mensual familiar (S/)*"));
        form.add(ingreso);
        form.add(new JLabel("Modalidad de compra*"));
        form.add(modalidad);

        String titulo = "Registrar cliente";
        if (existente != null) {
            titulo = "Modificar cliente";
            dni.setText(existente.getDni());
            if (ventas != null && ventas.clienteEnVenta(existente)) {
                // El DNI identifica al cliente en sus contratos.
                dni.setEditable(false);
            }
            nombres.setText(existente.getNombres());
            apellidos.setText(existente.getApellidos());
            nomConyuge.setText(existente.getNombresConyuge());
            dniConyuge.setText(existente.getDniConyuge());
            telefono.setText(existente.getTelefono());
            correo.setText(existente.getCorreo());
            ingreso.setText(String.valueOf(existente.getIngresoMensualFamiliar()));
        }
        int opcion = JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        String d = dni.getText().trim(), n = nombres.getText().trim(), a = apellidos.getText().trim();
        String ec = (String) estado.getSelectedItem(), nc = nomConyuge.getText().trim(), dc = dniConyuge.getText().trim();
        String t = telefono.getText().trim(), em = correo.getText().trim(), mod = (String) modalidad.getSelectedItem();
        double ing;
        try {
            ing = Double.parseDouble(ingreso.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El ingreso debe ser un número válido.");
            return;
        }

        if (!Validaciones.tieneDigitos(d, 8)) {
            JOptionPane.showMessageDialog(this, "El DNI debe tener exactamente 8 dígitos.");
            return;
        }
        if (n.isEmpty() || a.isEmpty() || ec == null || t.isEmpty() || em.isEmpty() || ingreso.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos obligatorios (*).");
            return;
        }
        if (!Validaciones.correoValido(em)) {
            JOptionPane.showMessageDialog(this, "Ingresa un correo válido.");
            return;
        }
        if (!Double.isFinite(ing) || ing <= 0) {
            JOptionPane.showMessageDialog(this, "El ingreso familiar debe ser mayor a cero.");
            return;
        }
        if (ec.equals("Casado") && (nc.isEmpty() || !Validaciones.tieneDigitos(dc, 8))) {
            JOptionPane.showMessageDialog(this, "Para estado civil Casado, registra nombres y DNI del cónyuge (8 dígitos).");
            return;
        }
        Cliente duplicado = buscarDni(d);
        if (duplicado != null && duplicado != existente) {
            JOptionPane.showMessageDialog(this, "Ya existe un cliente con ese DNI.");
            return;
        }

        ModalidadCompra m = crearModalidad(mod);
        if (existente == null) {
            if (cantidad == clientes.length) {
                clientes = ampliar(clientes);
            }
            clientes[cantidad] = new Cliente(d, n, a, ec, nc, dc, t, em, ing, m);
            cantidad++;
            JOptionPane.showMessageDialog(this, "Cliente registrado correctamente.");
        } else {
            existente.setDni(d);
            existente.setNombres(n);
            existente.setApellidos(a);
            existente.setEstadoCivil(ec);
            existente.setNombresConyuge(nc);
            existente.setDniConyuge(dc);
            existente.setTelefono(t);
            existente.setCorreo(em);
            existente.setIngresoMensualFamiliar(ing);
            existente.setModalidad(m);
            JOptionPane.showMessageDialog(this, "Cliente modificado correctamente.");
        }
        actualizarTabla(txtBuscar.getText().trim());
    }

    private ModalidadCompra crearModalidad(String nombre) {
        if (nombre.equals("Contado")) {
            return new Contado();
        }
        if (nombre.equals("Crédito Hipotecario")) {
            return new CreditoHipotecario();
        }
        return new CreditoMivivienda();
    }

    private Cliente[] ampliar(Cliente[] arreglo) {
        Cliente[] nuevo = new Cliente[arreglo.length * 2];
        for (int i = 0; i < arreglo.length; i++) {
            nuevo[i] = arreglo[i];
        }
        return nuevo;
    }

    private void eliminarSeleccionado() {
        Cliente c = seleccionado();
        if (c == null) {
            return;
        }
        if (ventas != null && ventas.clienteEnVenta(c)) {
            JOptionPane.showMessageDialog(this, "No se puede eliminar un cliente con contratos registrados.");
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this, "¿Eliminar a " + c.nombreCompleto() + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }
        int indice = -1;
        for (int i = 0; i < cantidad; i++) {
            if (clientes[i] == c) {
                indice = i;
                break;
            }
        }
        if (indice >= 0) {
            for (int i = indice; i < cantidad - 1; i++) {
                clientes[i] = clientes[i + 1];
            }
            cantidad--;
            clientes[cantidad] = null;
        }
        actualizarTabla(txtBuscar.getText().trim());
    }

    private void mostrarCondiciones() {
        Cliente c = seleccionado();
        if (c == null) {
            return;
        }
        ModalidadCompra m = c.getModalidad();
        // Se muestra un ejemplo sobre S/ 100,000; los valores de política son referenciales.
        double ejemplo = 100000;
        String texto = "Modalidad: " + m.getNombre() + "\n\nEjemplo con un precio de S/ " + String.format("%.2f", ejemplo)
                + "\nDescuento/bono aplicado: S/ " + String.format("%.2f", m.calcularDescuento(ejemplo))
                + "\nCuota inicial mínima referencial: S/ " + String.format("%.2f", m.calcularCuotaInicialMinima(ejemplo))
                + "\nMonto financiado referencial: S/ " + String.format("%.2f", m.calcularMontoFinanciado(ejemplo));
        JOptionPane.showMessageDialog(this, texto, "Condiciones referenciales de compra", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarTabla(String filtro) {
        modelo.setRowCount(0);
        String f = filtro.toLowerCase();
        for (int i = 0; i < cantidad; i++) {
            Cliente c = clientes[i];
            String buscar = (c.getDni() + " " + c.getNombres() + " " + c.getApellidos()).toLowerCase();
            if (f.isEmpty() || buscar.contains(f)) {
                modelo.addRow(new Object[]{c.getDni(), c.getNombres(), c.getApellidos(), c.getEstadoCivil(),
                    c.getNombresConyuge(), c.getTelefono(), c.getCorreo(), String.format("S/ %.2f", c.getIngresoMensualFamiliar()), c.getModalidad().getNombre()});
            }
        }
    }
}
