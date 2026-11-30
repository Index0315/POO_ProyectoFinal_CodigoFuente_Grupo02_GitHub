package ventas;

import javax.swing.SwingUtilities;

public class MainVentas {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaVentas().setVisible(true));
    }
}
