package avanceobra;

import javax.swing.SwingUtilities;

public class MainAvanceObra {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaAvanceObra(new GestorAvanceObra()).setVisible(true));
    }
}
