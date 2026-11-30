package app;

import interfaz.*;
import gestion.Sistema;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        Estilo.aplicar();
        SwingUtilities.invokeLater(() -> new FrmLogin(new Sistema()).setVisible(true));
    }
}
