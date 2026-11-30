package avanceobra;

public class ObservacionGarantia {

    private String contrato;
    private String cliente;
    private String descripcion;
    private String fechaRegistro;
    private boolean cerrada;

    public ObservacionGarantia(String contrato, String cliente, String descripcion, String fechaRegistro) {
        this.contrato = contrato;
        this.cliente = cliente;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
        cerrada = false;
    }

    public String getContrato() {
        return contrato;
    }

    public String getCliente() {
        return cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public boolean isCerrada() {
        return cerrada;
    }

    public void cerrar() {
        cerrada = true;
    }
}
