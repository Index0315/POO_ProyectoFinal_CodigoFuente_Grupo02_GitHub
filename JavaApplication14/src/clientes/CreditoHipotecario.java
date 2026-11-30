package clientes;

public class CreditoHipotecario implements ModalidadCompra {

    // Porcentaje supuesto para la demostración; el documento guía no fija el mínimo.
    private static final double CUOTA_INICIAL_MINIMA = 0.20;

    public String getNombre() {
        return "Crédito Hipotecario";
    }

    public double calcularDescuento(double precio) {
        return 0;
    }

    public double calcularCuotaInicialMinima(double precio) {
        return precio * CUOTA_INICIAL_MINIMA;
    }

    public double calcularMontoFinanciado(double precio) {
        return precio - calcularCuotaInicialMinima(precio);
    }
}
