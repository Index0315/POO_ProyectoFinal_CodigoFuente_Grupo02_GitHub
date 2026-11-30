package clientes;

import javax.swing.SwingUtilities;

public class MainClientes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaClientes().setVisible(true));
    }
}
