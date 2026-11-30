package clientes;

public interface ModalidadCompra {

    String getNombre();

    double calcularDescuento(double precio);

    double calcularCuotaInicialMinima(double precio);

    double calcularMontoFinanciado(double precio);
}
