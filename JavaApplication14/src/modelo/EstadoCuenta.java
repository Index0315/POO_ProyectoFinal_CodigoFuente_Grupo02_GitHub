package modelo;

public class EstadoCuenta {

    private Venta venta;

    public EstadoCuenta(Venta v) {
        venta = v;
    }

    public double calcularSaldo() {
        if (venta == null) {
            return 0;
        }
        return venta.getCronograma() == null ? venta.getMontoFinanciado() : venta.getCronograma().getSaldoPendiente();
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta v) {
        venta = v;
    }
}
