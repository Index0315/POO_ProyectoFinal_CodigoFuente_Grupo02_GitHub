package modelo;

import java.time.LocalDate;

public abstract class Comprobante {

    private String serie, numero;
    private Venta venta;
    private LocalDate fecha;
    private double subtotal, igv, total;

    public Comprobante(String s, String n, Venta v, LocalDate f, double sub, double igv) {
        serie = s;
        numero = n;
        venta = v;
        fecha = f;
        subtotal = sub;
        this.igv = igv;
        total = sub + igv;
    }

    public abstract String getTipo();

    public String getSerie() {
        return serie;
    }

    public void setSerie(String v) {
        serie = v;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String v) {
        numero = v;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta v) {
        venta = v;
    }

    public LocalDate getFechaEmision() {
        return fecha;
    }

    public void setFechaEmision(LocalDate v) {
        fecha = v;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double v) {
        subtotal = v;
    }

    public double getIgv() {
        return igv;
    }

    public void setIgv(double v) {
        igv = v;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double v) {
        total = v;
    }
}
