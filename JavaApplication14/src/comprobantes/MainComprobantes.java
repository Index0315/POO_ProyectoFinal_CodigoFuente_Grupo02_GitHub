package comprobantes;

import javax.swing.SwingUtilities;

public class MainComprobantes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaComprobantes().setVisible(true));
    }
}
