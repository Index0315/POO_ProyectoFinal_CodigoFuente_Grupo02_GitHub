package comprobantes;

import java.time.LocalDate;

public class Comprobante {

    private String numero;
    private String tipo;
    private String contrato;
    private String cliente;
    private String dni;
    private double pago;
    private double interes;

    public double getInteres() {
        return interes;
    }
    private double baseConstruccion;
    private double igv;
    private double total;
    private LocalDate fecha;
    private String ruc;
    private String razonSocial;

    public Comprobante(String numero, String tipo, String contrato, String cliente, String dni,
            double pago, String ruc, String razonSocial) {
        this(numero, tipo, contrato, cliente, dni, pago, 0, ruc, razonSocial);
    }

    public Comprobante(String numero, String tipo, String contrato, String cliente, String dni,
            double pago, double interes, String ruc, String razonSocial) {
        this.interes = interes;
        this.numero = numero;
        this.tipo = tipo;
        this.contrato = contrato;
        this.cliente = cliente;
        this.dni = dni;
        this.pago = pago;
        this.fecha = LocalDate.now();
        this.ruc = "";
        this.razonSocial = "";
        if (ruc != null) {
            this.ruc = ruc;
        }
        if (razonSocial != null) {
            this.razonSocial = razonSocial;
        }
        // 50% del pago se considera correspondiente a construccion y es gravado.
        this.baseConstruccion = pago * 0.50;
        this.igv = Math.round(baseConstruccion * 0.18 * 100) / 100.0;
        this.total = Math.round((pago + interes + igv) * 100) / 100.0;
    }

    public String getNumero() {
        return numero;
    }

    public String getTipo() {
        return tipo;
    }

    public String getContrato() {
        return contrato;
    }

    public String getCliente() {
        return cliente;
    }

    public String getDni() {
        return dni;
    }

    public double getPago() {
        return pago;
    }

    public double getBaseConstruccion() {
        return baseConstruccion;
    }

    public double getIgv() {
        return igv;
    }

    public double getTotal() {
        return total;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String toString() {
        return numero + " | " + fecha + " | " + tipo + " | Contrato " + contrato + " | " + cliente + " | Pago S/ " + String.format("%.2f", pago) + " | IGV S/ " + String.format("%.2f", igv) + " | Total S/ " + String.format("%.2f", total);
    }
}

