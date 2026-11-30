package modelo;

public interface ModalidadCompra {

    double calcularDescuento(double precio);

    double calcularMontoFinanciado(double precio, double inicial);

    String getNombreModalidad();
}
