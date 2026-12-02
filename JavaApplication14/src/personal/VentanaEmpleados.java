/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import proyectosdepartamentos.Proyecto;
import proyectosdepartamentos.VentanaProyectos;
/**
 *
 * @author LOQ Lenovo
 */
public class VentanaEmpleados extends JFrame {
    private GestionEmpleados gestion;
    private VentanaProyectos proyectos;
    private Empleado usuarioActual;
    private DefaultTableModel modelo;
    private JTable tabla;

    public VentanaEmpleados(GestionEmpleados gestion, VentanaProyectos proyectos) {
        this.gestion = gestion;
        this.proyectos = proyectos;
        setTitle("Gestion de personal");
        setSize(850, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        modelo = new DefaultTableModel(new String[]{"DNI", "Nombres", "Apellidos",
            "Usuario", "Cargo", "CIP", "Proyecto"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        JButton registrar = new JButton("Registrar");
        JButton modificar = new JButton("Modificar");
        JButton eliminar = new JButton("Eliminar");
        botones.add(registrar);
        botones.add(modificar);
        botones.add(eliminar);
        add(botones, BorderLayout.SOUTH);
        registrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                formulario(-1);
            }
        });
        modificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificar();
            }
        });
        eliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        actualizarTabla();
    }

    public void setUsuarioActual(Empleado empleado) {
        usuarioActual = empleado;
        actualizarTabla();
    }

    private void modificar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mensaje("Seleccione un empleado.");
            return;
        }
        formulario(fila);
    }

    private void formulario(int fila) {
        Empleado anterior = null;
        if (fila >= 0) anterior = gestion.getEmpleados()[fila];
        JTextField dni = new JTextField();
        JTextField nombres = new JTextField();
        JTextField apellidos = new JTextField();
        JTextField usuario = new JTextField();
        JPasswordField clave = new JPasswordField();
        JComboBox<String> rol = new JComboBox<>(new String[]{"Administrador",
            "Asesor Inmobiliario", "Ingeniero Residente"});
        JTextField cip = new JTextField();
        JComboBox<String> proyecto = new JComboBox<>();
        proyecto.addItem("");
        for (Proyecto p : proyectos.getProyectos()) proyecto.addItem(p.getCodigo());
        if (anterior != null) {
            dni.setText(anterior.getDni());
            nombres.setText(anterior.getNombres());
            apellidos.setText(anterior.getApellidos());
            usuario.setText(anterior.getUsuario());
            rol.setSelectedItem(anterior.getRol());
            cip.setText(anterior.getCip());
            proyecto.setSelectedItem(anterior.getProyecto());
            if (anterior == usuarioActual) {
                rol.setEnabled(false);
                dni.setEditable(false);
                usuario.setEditable(false);
            }
        }
        boolean ingeniero = rol.getSelectedItem().equals("Ingeniero Residente");
        cip.setEnabled(ingeniero);
        proyecto.setEnabled(ingeniero);
        rol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean esIngeniero = rol.getSelectedItem().equals("Ingeniero Residente");
                cip.setEnabled(esIngeniero);
                proyecto.setEnabled(esIngeniero);
            }
        });
        Object[] campos = {"DNI", dni, "Nombres", nombres, "Apellidos", apellidos,
            "Usuario", usuario, "Clave (vacia conserva la anterior al modificar)", clave,
            "Cargo", rol, "CIP (solo ingeniero)", cip, "Proyecto (solo ingeniero)", proyecto};
        if (JOptionPane.showConfirmDialog(this, campos, "Datos del empleado",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String nuevaClave = new String(clave.getPassword());
        if (nuevaClave.isEmpty() && anterior != null) nuevaClave = anterior.getClave();
        String cargo = rol.getSelectedItem().toString();
        String numCip = "", codigoProyecto = "";
        if (cargo.equals("Ingeniero Residente")) {
            numCip = cip.getText().trim();
            if (proyecto.getSelectedItem() != null) {
                codigoProyecto = proyecto.getSelectedItem().toString();
            }
            boolean existe = false;
            for (Proyecto p : proyectos.getProyectos()) {
                if (p.getCodigo().equalsIgnoreCase(codigoProyecto)) {
                    existe = true;
                }
            }
            if (!existe) {
                mensaje("Seleccione un proyecto registrado.");
                return;
            }
        }
        Empleado nuevo = new Empleado(dni.getText().trim(), nombres.getText().trim(),
                apellidos.getText().trim(), usuario.getText().trim(), nuevaClave,
                cargo, numCip, codigoProyecto);
        String error = gestion.validar(nuevo, fila);
        if (!error.isEmpty()) { mensaje(error); return; }
        boolean guardado;
        if (fila == -1) guardado = gestion.registrar(nuevo);
        else guardado = gestion.modificar(fila, nuevo);
        if (!guardado) { mensaje("No se pudo guardar el empleado."); return; }
        actualizarTabla();
        mensaje("Empleado guardado correctamente.");
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) { mensaje("Seleccione un empleado."); return; }
        if (gestion.getEmpleados()[fila] == usuarioActual) {
            mensaje("No puede eliminar su propia cuenta durante la sesion.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Eliminar empleado?", "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            gestion.eliminar(fila);
            actualizarTabla();
        }
    }

    private void actualizarTabla() {
        modelo.setRowCount(0);
        for (int i = 0; i < gestion.getCantidad(); i++) {
            Empleado e = gestion.getEmpleados()[i];
            modelo.addRow(new Object[]{e.getDni(), e.getNombres(), e.getApellidos(),
                e.getUsuario(), e.getRol(), e.getCip(), e.getProyecto()});
        }
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }
}
