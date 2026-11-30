package reportes;

public class DatoMorosidad {

    private String cliente, contrato, proyecto;
    private double montoAdeudado;
    private int diasAtraso;

    public DatoMorosidad(String cliente, String contrato, String proyecto, double montoAdeudado, int diasAtraso) {
        this.cliente = cliente;
        this.contrato = contrato;
        this.proyecto = proyecto;
        this.montoAdeudado = montoAdeudado;
        this.diasAtraso = diasAtraso;
    }

    public String getCliente() {
        return cliente;
    }

    public String getContrato() {
        return contrato;
    }

    public String getProyecto() {
        return proyecto;
    }

    public double getMontoAdeudado() {
        return montoAdeudado;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }
}
