package interfaz;

import gestion.Sistema;
import modelo.Empleado;
import javax.swing.*;
import java.awt.*;

public class FrmLogin extends JFrame {

    public FrmLogin(Sistema sistema) {
        setTitle("Constructora | Acceso");
        setSize(430, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        p.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 5, 8, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel title = Estilo.titulo("CONSTRUCTORA");
        title.setHorizontalAlignment(0);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        p.add(title, c);
        c.gridwidth = 1;
        c.gridy++;
        p.add(new JLabel("Usuario"), c);
        JTextField user = new JTextField(18);
        c.gridx = 1;
        p.add(user, c);
        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel("Contraseña"), c);
        JPasswordField pass = new JPasswordField(18);
        c.gridx = 1;
        p.add(pass, c);
        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        JButton entrar = Estilo.boton("INGRESAR");
        p.add(entrar, c);
        JLabel hint = new JLabel("Acceso inicial: admin / admin123", 0);
        c.gridy++;
        p.add(hint, c);
        add(p);
        entrar.addActionListener(e -> {
            Empleado emp = sistema.autenticar(user.getText().trim(), new String(pass.getPassword()));
            if (emp == null) {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos", "Acceso denegado", 0);
            } else {
                dispose();
                new FrmPrincipal(sistema).setVisible(true);
            }
        });
        getRootPane().setDefaultButton(entrar);
    }
}
