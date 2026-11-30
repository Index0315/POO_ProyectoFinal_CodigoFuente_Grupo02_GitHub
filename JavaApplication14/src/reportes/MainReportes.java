package reportes;

import javax.swing.SwingUtilities;

public class MainReportes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaReportes().setVisible(true));
    }
}
