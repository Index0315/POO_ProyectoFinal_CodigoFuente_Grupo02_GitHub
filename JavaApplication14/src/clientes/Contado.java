package clientes;

public class Contado implements ModalidadCompra {

    // Porcentaje supuesto para la demostración; el documento guía no fija el descuento.
    private static final double DESCUENTO = 0.05;

    public String getNombre() {
        return "Contado";
    }

    public double calcularDescuento(double precio) {
        return precio * DESCUENTO;
    }

    public double calcularCuotaInicialMinima(double precio) {
        return precio - calcularDescuento(precio);
    }

    public double calcularMontoFinanciado(double precio) {
        return 0;
    }
}
