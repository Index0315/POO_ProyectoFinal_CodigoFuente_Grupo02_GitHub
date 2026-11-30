package interfaz;

import java.awt.*;
import javax.swing.*;

public class Estilo {

    public static final Color AZUL = new Color(22, 48, 79), DORADO = new Color(196, 155, 75), FONDO = new Color(245, 247, 250);

    public static void aplicar() {
        UIManager.put("Panel.background", FONDO);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", 0, 13));
    }

    public static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        b.setBackground(AZUL);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        return b;
    }

    public static JLabel titulo(String s) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("SansSerif", Font.BOLD, 22));
        l.setForeground(AZUL);
        return l;
    }
}
