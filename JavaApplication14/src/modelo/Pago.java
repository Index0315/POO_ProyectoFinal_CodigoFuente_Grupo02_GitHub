package modelo;

import java.time.LocalDate;

public class Pago {

    private String codigo, medioPago;
    private Venta venta;
    private double monto;
    private LocalDate fecha;
    private Cuota cuota;

    public Pago(String codigo, Venta venta, double monto, LocalDate fecha, String medio, Cuota cuota) {
        this.codigo = codigo;
        this.venta = venta;
        this.monto = monto;
        this.fecha = fecha;
        medioPago = medio;
        this.cuota = cuota;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta v) {
        venta = v;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double v) {
        monto = v;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate v) {
        fecha = v;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(String v) {
        medioPago = v;
    }

    public Cuota getCuota() {
        return cuota;
    }

    public void setCuota(Cuota v) {
        cuota = v;
    }
}
