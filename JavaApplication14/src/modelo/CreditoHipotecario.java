package modelo;

public class CreditoHipotecario implements ModalidadCompra {

    private double porcentajeInicialMinimo;
    private String banco;

    public CreditoHipotecario(double porc, String banco) {
        porcentajeInicialMinimo = porc;
        this.banco = banco;
    }

    public double calcularDescuento(double p) {
        return 0;
    }

    public double calcularMontoFinanciado(double p, double inicial) {
        return Math.max(0, p - inicial);
    }

    public String getNombreModalidad() {
        return "Crédito hipotecario";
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

    public String getBanco() {
        return banco;
    }

    public void setBanco(String v) {
        banco = v;
    }
}
