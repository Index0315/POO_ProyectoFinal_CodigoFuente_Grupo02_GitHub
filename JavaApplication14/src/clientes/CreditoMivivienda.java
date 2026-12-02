package clientes;

public class CreditoMivivienda implements ModalidadCompra {

    // Valores ilustrativos. Confirmar topes y bono vigentes antes de usarlos en ventas reales.
    private static final double BONO_REFERENCIAL = 25000.0;
    private static final double PRECIO_MAXIMO_REFERENCIAL = 300000.0;

    public String getNombre() {
        return "Crédito Mivivienda";
    }

    public double calcularDescuento(double precio) {
        if (precio <= PRECIO_MAXIMO_REFERENCIAL) {
            return BONO_REFERENCIAL;
        }
        return 0;
    }

    public double calcularCuotaInicialMinima(double precio) {
        return 0;
    }

    public double calcularMontoFinanciado(double precio) {
        return Math.max(0, precio - calcularDescuento(precio));
    }
}
