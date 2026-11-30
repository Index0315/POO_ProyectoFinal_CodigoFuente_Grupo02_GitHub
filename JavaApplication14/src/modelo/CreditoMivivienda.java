package modelo;

public class CreditoMivivienda implements ModalidadCompra {

    private double porcentajeInicialMinimo, bono, valorMaximoUnidad;

    public CreditoMivivienda(double porc, double bono, double max) {
        porcentajeInicialMinimo = porc;
        this.bono = bono;
        valorMaximoUnidad = max;
    }

    public double calcularDescuento(double p) {
        return p <= valorMaximoUnidad ? bono : 0;
    }

    public double calcularMontoFinanciado(double p, double i) {
        return Math.max(0, p - i - calcularDescuento(p));
    }

    public String getNombreModalidad() {
        return "Mivivienda";
    }

    public boolean validarInicial(double p, double i) {
        return i >= p * porcentajeInicialMinimo;
    }

    public double getPorcentajeInicialMinimo() {
        return porcentajeInicialMinimo;
    }

    public void setPorcentajeInicialMinimo(double v) {
        porcentajeInicialMinimo = v;
    }

    public double getBono() {
        return bono;
    }

    public void setBono(double v) {
        bono = v;
    }

    public double getValorMaximoUnidad() {
        return valorMaximoUnidad;
    }

    public void setValorMaximoUnidad(double v) {
        valorMaximoUnidad = v;
    }
}
