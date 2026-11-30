package pagos;

import javax.swing.SwingUtilities;

public class MainCronograma {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestorCronograma gestor = new GestorCronograma();
            VentanaCronograma ventana = new VentanaCronograma(gestor);
            ventana.setVisible(true);
        });
    }
}
