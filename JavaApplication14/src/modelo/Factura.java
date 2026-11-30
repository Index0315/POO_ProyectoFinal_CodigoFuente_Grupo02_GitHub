package modelo;

import java.time.LocalDate;

public class Factura extends Comprobante {

    private String ruc, razonSocial;

    public Factura(String s, String n, Venta v, LocalDate f, double sub, double igv, String ruc, String razon) {
        super(s, n, v, f, sub, igv);
        this.ruc = ruc;
        razonSocial = razon;
    }

    public String getTipo() {
        return "Factura";
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String v) {
        ruc = v;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String v) {
        razonSocial = v;
    }
}
