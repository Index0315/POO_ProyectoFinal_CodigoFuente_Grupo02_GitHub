package MainGUI;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.awt.*;
import personal.Empleado;
import personal.GestionEmpleados;

public class VentanaLogin extends JFrame {
    private JTextField txtUsuario = new JTextField(15);
    private JPasswordField txtClave = new JPasswordField(15);
    private GestionEmpleados gestion;
    private MainGUI principal;

    public VentanaLogin(MainGUI principal, GestionEmpleados gestion) {
        this.principal = principal;
        this.gestion = gestion;
        setTitle("Ingreso al sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 8));
        campos.add(new JLabel("Usuario:"));
        campos.add(txtUsuario);
        campos.add(new JLabel("Contrasena:"));
        campos.add(txtClave);
        panel.add(campos, BorderLayout.CENTER);
        JPanel botones = new JPanel();
        JButton aceptar = new JButton("Ingresar");
        JButton cancelar = new JButton("Salir");
        botones.add(aceptar);
        botones.add(cancelar);
        panel.add(botones, BorderLayout.SOUTH);
        aceptar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ingresar();
            }
        });
        cancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        getRootPane().setDefaultButton(aceptar);
        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    public void limpiarCampos() {
        txtUsuario.setText("");
        txtClave.setText("");
    }

    private void ingresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contrasena.");
            return;
        }
        Empleado empleado = gestion.validarLogin(usuario, clave);
        if (empleado == null) {
            JOptionPane.showMessageDialog(this, "Usuario o contrasena incorrectos.");
            return;
        }
        principal.iniciarSesion(empleado);
        limpiarCampos();
    }
}
