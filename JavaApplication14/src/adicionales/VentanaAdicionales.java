package adicionales;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaAdicionales extends JFrame {

    private Adicional[] adicionales = new Adicional[100];
    private int cantidadAdicionales = 0;
    private PaquetePromocional[] paquetes = new PaquetePromocional[100];
    private int cantidadPaquetes = 0;
    private DefaultTableModel modeloAdicionales;
    private DefaultTableModel modeloPaquetes;
    private JTable tablaAdicionales;
    private JTable tablaPaquetes;
    private proyectosdepartamentos.VentanaProyectos proyectos;

    public void setProyectos(proyectosdepartamentos.VentanaProyectos proyectos) {
        this.proyectos = proyectos;
    }

    private boolean existeProyecto(String codigo) {
        if (proyectos == null) return true;
        for (proyectosdepartamentos.Proyecto p : proyectos.getProyectos()) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return true;
        }
        return false;
    }

    public Adicional[] getAdicionales(String codigo) {
        int n = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equalsIgnoreCase(codigo)) n++;
        }
        Adicional[] resultado = new Adicional[n];
        n = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equalsIgnoreCase(codigo)) resultado[n++] = adicionales[i];
        }
        return resultado;
    }

    public PaquetePromocional[] getPaquetes(String codigo) {
        int n = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getCodigoProyecto().equalsIgnoreCase(codigo)) n++;
        }
        PaquetePromocional[] resultado = new PaquetePromocional[n];
        n = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getCodigoProyecto().equalsIgnoreCase(codigo)) resultado[n++] = paquetes[i];
        }
        return resultado;
    }

    public void refrescarTablas() {
        actualizarTablaAdicionales();
        actualizarTablaPaquetes();
    }


    public VentanaAdicionales() {
        setTitle("Gestión de Adicionales y Paquetes Promocionales");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        crearInterfaz();
    }

    private void crearInterfaz() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Adicionales", crearPanelAdicionales());
        tabs.addTab("Paquetes promocionales", crearPanelPaquetes());
        add(tabs);
    }

    private JPanel crearPanelAdicionales() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        modeloAdicionales = new DefaultTableModel(new String[]{"Código", "Nombre", "Proyecto", "Precio (S/)", "Cantidad"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAdicionales = new JTable(modeloAdicionales);
        panel.add(new JScrollPane(tablaAdicionales), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        JButton registrar = new JButton("Registrar");
        JButton modificar = new JButton("Modificar");
        JButton eliminar = new JButton("Eliminar");
        JButton actualizar = new JButton("Actualizar tabla");
        registrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarAdicional();
            }
        });
        modificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarAdicional();
            }
        });
        eliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarAdicional();
            }
        });
        actualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTablaAdicionales();
            }
        });
        botones.add(registrar);
        botones.add(modificar);
        botones.add(eliminar);
        botones.add(actualizar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelPaquetes() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        modeloPaquetes = new DefaultTableModel(new String[]{"Paquete", "Proyecto", "Adicionales incluidos", "Precio promocional (S/)"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPaquetes = new JTable(modeloPaquetes);
        panel.add(new JScrollPane(tablaPaquetes), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        JButton registrar = new JButton("Registrar paquete");
        JButton modificar = new JButton("Modificar");
        JButton eliminar = new JButton("Eliminar");
        JButton actualizar = new JButton("Actualizar tabla");
        registrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarPaquete();
            }
        });
        modificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarPaquete();
            }
        });
        eliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarPaquete();
            }
        });
        actualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTablaPaquetes();
            }
        });
        botones.add(registrar);
        botones.add(modificar);
        botones.add(eliminar);
        botones.add(actualizar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void registrarAdicional() {
        JTextField codigo = new JTextField();
        JTextField nombre = new JTextField();
        JTextField proyecto = new JTextField();
        JTextField precio = new JTextField();
        JTextField cantidad = new JTextField();
        Object[] campos = {"Código:", codigo, "Nombre:", nombre, "Código del proyecto:", proyecto, "Precio:", precio, "Cantidad disponible:", cantidad};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar adicional", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String cod = codigo.getText().trim();
            String nom = nombre.getText().trim();
            String proj = proyecto.getText().trim();
            double pre = Double.parseDouble(precio.getText().trim());
            int cant = Integer.parseInt(cantidad.getText().trim());
            if (cod.isEmpty() || nom.isEmpty() || proj.isEmpty() || !Double.isFinite(pre) || pre < 0 || cant < 0) {
                throw new IllegalArgumentException("Revise los campos: no deben estar vacíos ni contener valores negativos.");
            }
            if (!existeProyecto(proj)) throw new IllegalArgumentException("El proyecto no existe.");
            if (buscarAdicional(cod, proj) != -1) {
                throw new IllegalArgumentException("Ya existe un adicional con ese código en este proyecto.");
            }
            if (cantidadAdicionales == adicionales.length) {
                ampliarAdicionales();
            }
            adicionales[cantidadAdicionales] = new Adicional(cod, nom, pre, cant, proj);
            cantidadAdicionales++;
            actualizarTablaAdicionales();
        } catch (NumberFormatException ex) {
            mostrarError("Precio o cantidad no válidos.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void modificarAdicional() {
        int fila = tablaAdicionales.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un adicional de la tabla.");
            return;
        }
        Adicional a = adicionales[fila];
        JTextField nombre = new JTextField(a.getNombre());
        JTextField precio = new JTextField(String.valueOf(a.getPrecio()));
        JTextField cantidad = new JTextField(String.valueOf(a.getCantidadDisponible()));
        Object[] campos = {"Nombre:", nombre, "Precio:", precio, "Cantidad disponible:", cantidad};
        if (JOptionPane.showConfirmDialog(this, campos, "Modificar adicional", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double p = Double.parseDouble(precio.getText().trim());
            int c = Integer.parseInt(cantidad.getText().trim());
            if (nombre.getText().trim().isEmpty() || !Double.isFinite(p) || p < 0 || c < 0) {
                throw new IllegalArgumentException("Nombre obligatorio y valores no negativos.");
            }
            a.setNombre(nombre.getText().trim());
            a.setPrecio(p);
            a.setCantidadDisponible(c);
            actualizarTablaAdicionales();
            actualizarTablaPaquetes();
        } catch (NumberFormatException ex) {
            mostrarError("Precio o cantidad no válidos.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminarAdicional() {
        int fila = tablaAdicionales.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un adicional.");
            return;
        }
        Adicional a = adicionales[fila];
        if (a.getCantidadReservada() > 0) { mostrarError("El adicional pertenece a una venta."); return; }
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].contieneAdicional(a)) {
                mostrarError("No se puede eliminar: el adicional está incluido en un paquete.");
                return;
            }
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + a.getNombre() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        for (int i = fila; i < cantidadAdicionales - 1; i++) {
            adicionales[i] = adicionales[i + 1];
        }
        cantidadAdicionales--;
        adicionales[cantidadAdicionales] = null;
        actualizarTablaAdicionales();
    }

    private void registrarPaquete() {
        JTextField nombre = new JTextField();
        JTextField proyecto = new JTextField();
        JTextField precio = new JTextField();
        Object[] campos = {"Nombre del paquete:", nombre, "Código del proyecto:", proyecto, "Precio promocional cerrado:", precio};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar paquete", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String nom = nombre.getText().trim(), proj = proyecto.getText().trim();
            double p = Double.parseDouble(precio.getText().trim());
            if (nom.isEmpty() || proj.isEmpty() || !Double.isFinite(p) || p < 0) {
                throw new IllegalArgumentException("Nombre/proyecto obligatorios y precio no negativo.");
            }
            if (!existeProyecto(proj)) throw new IllegalArgumentException("El proyecto no existe.");
            Adicional[] seleccionados = seleccionarAdicionales(proj);
            if (seleccionados == null) {
                return;
            }
            if (cantidadPaquetes == paquetes.length) {
                ampliarPaquetes();
            }
            paquetes[cantidadPaquetes] = new PaquetePromocional(nom, proj, seleccionados, p);
            cantidadPaquetes++;
            actualizarTablaPaquetes();
        } catch (NumberFormatException ex) {
            mostrarError("Precio promocional no válido.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Adicional[] seleccionarAdicionales(String codigoProyecto) {
        int disponibles = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equalsIgnoreCase(codigoProyecto)) {
                disponibles++;
            }
        }
        if (disponibles == 0) {
            mostrarError("No hay adicionales registrados para ese proyecto.");
            return null;
        }
        String[] opciones = new String[disponibles];
        Adicional[] referencias = new Adicional[disponibles];
        int pos = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equalsIgnoreCase(codigoProyecto)) {
                referencias[pos] = adicionales[i];
                opciones[pos] = adicionales[i].toString();
                pos++;
            }
        }
        JList<String> lista = new JList<>(opciones);
        lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        int resultado = JOptionPane.showConfirmDialog(this, new JScrollPane(lista), "Seleccione adicionales (Ctrl/Shift para varios)", JOptionPane.OK_CANCEL_OPTION);
        if (resultado != JOptionPane.OK_OPTION) {
            return null;
        }
        int[] indices = lista.getSelectedIndices();
        if (indices.length == 0) {
            mostrarError("Seleccione al menos un adicional.");
            return null;
        }
        Adicional[] seleccion = new Adicional[20];
        int n = 0;
        for (int i = 0; i < indices.length; i++) {
            Adicional a = referencias[indices[i]];
            String texto = JOptionPane.showInputDialog(this, "Cantidad de " + a.getNombre() + " en el paquete:", "1");
            if (texto == null) return null;
            int cantidad = Integer.parseInt(texto);
            if (cantidad <= 0 || n + cantidad > seleccion.length) {
                mostrarError("Un paquete debe contener de 1 a 20 productos.");
                return null;
            }
            for (int j = 0; j < cantidad; j++) seleccion[n++] = a;
        }
        return seleccion;
    }

    private void modificarPaquete() {
        int fila = tablaPaquetes.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un paquete.");
            return;
        }
        PaquetePromocional p = paquetes[fila];
        JTextField nombre = new JTextField(p.getNombre());
        JTextField precio = new JTextField(String.valueOf(p.getPrecioPromocional()));
        Object[] campos = {"Nombre:", nombre, "Precio promocional:", precio};
        if (JOptionPane.showConfirmDialog(this, campos, "Modificar paquete", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double valor = Double.parseDouble(precio.getText().trim());
            if (nombre.getText().trim().isEmpty() || !Double.isFinite(valor) || valor < 0) {
                throw new IllegalArgumentException("Nombre obligatorio y precio no negativo.");
            }
            if (JOptionPane.showConfirmDialog(this, "Cambiar tambien los adicionales incluidos?", "Paquete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                Adicional[] seleccion = seleccionarAdicionales(p.getCodigoProyecto());
                if (seleccion == null) return;
                paquetes[fila] = new PaquetePromocional(nombre.getText().trim(), p.getCodigoProyecto(), seleccion, valor);
            } else {
                p.setNombre(nombre.getText().trim());
                p.setPrecioPromocional(valor);
            }
            actualizarTablaPaquetes();
        } catch (NumberFormatException ex) {
            mostrarError("Precio promocional no válido.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminarPaquete() {
        int fila = tablaPaquetes.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un paquete.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el paquete " + paquetes[fila].getNombre() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        for (int i = fila; i < cantidadPaquetes - 1; i++) {
            paquetes[i] = paquetes[i + 1];
        }
        cantidadPaquetes--;
        paquetes[cantidadPaquetes] = null;
        actualizarTablaPaquetes();
    }

    private int buscarAdicional(String codigo, String proyecto) {
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionales[i].getCodigo().equalsIgnoreCase(codigo) && adicionales[i].getCodigoProyecto().equalsIgnoreCase(proyecto)) {
                return i;
            }
        }
        return -1;
    }

    private void actualizarTablaAdicionales() {
        modeloAdicionales.setRowCount(0);
        for (int i = 0; i < cantidadAdicionales; i++) {
            Adicional a = adicionales[i];
            modeloAdicionales.addRow(new Object[]{a.getCodigo(), a.getNombre(), a.getCodigoProyecto(), String.format("%.2f", a.getPrecio()), a.getCantidadDisponible()});
        }
    }

    private void actualizarTablaPaquetes() {
        modeloPaquetes.setRowCount(0);
        for (int i = 0; i < cantidadPaquetes; i++) {
            PaquetePromocional p = paquetes[i];
            modeloPaquetes.addRow(new Object[]{p.getNombre(), p.getCodigoProyecto(), p.getDetalleAdicionales(), String.format("%.2f", p.getPrecioPromocional())});
        }
    }

    private void ampliarAdicionales() {
        Adicional[] nuevo = new Adicional[adicionales.length * 2];
        for (int i = 0; i < adicionales.length; i++) {
            nuevo[i] = adicionales[i];
        }
        adicionales = nuevo;
    }

    private void ampliarPaquetes() {
        PaquetePromocional[] nuevo = new PaquetePromocional[paquetes.length * 2];
        for (int i = 0; i < paquetes.length; i++) {
            nuevo[i] = paquetes[i];
        }
        paquetes = nuevo;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
    }
}
