package modelo;

import java.time.LocalDate;

public class Boleta extends Comprobante {

    public Boleta(String s, String n, Venta v, LocalDate f, double sub, double igv) {
        super(s, n, v, f, sub, igv);
    }

    public String getTipo() {
        return "Boleta";
    }
}
