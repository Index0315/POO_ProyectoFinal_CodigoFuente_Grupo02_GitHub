package modelo;

public class CompraContado implements ModalidadCompra {

    private double porcentajeDescuento;

    public CompraContado(double porcentaje) {
        porcentajeDescuento = porcentaje;
    }

    public double calcularDescuento(double precio) {
        return precio * porcentajeDescuento;
    }

    public double calcularMontoFinanciado(double precio, double inicial) {
        return 0;
    }

    public String getNombreModalidad() {
        return "Contado";
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double v) {
        porcentajeDescuento = v;
    }
}
