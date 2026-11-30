package modelo;

import java.time.LocalDate;

public class Cuota {

    private int numero;
    private double monto, interesMora;
    private LocalDate vencimiento, fechaPago;
    private boolean pagada;

    public Cuota(int n, double monto, LocalDate vencimiento) {
        numero = n;
        this.monto = monto;
        this.vencimiento = vencimiento;
    }

    public boolean registrarPago(LocalDate fecha, double pago) {
        if (pagada || pago < monto + interesMora) {
            return false;
        }
        pagada = true;
        fechaPago = fecha;
        return true;
    }

    public boolean estaVencida(LocalDate hoy) {
        return !pagada && vencimiento.isBefore(hoy);
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int v) {
        numero = v;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double v) {
        monto = v;
    }

    public double getInteresMora() {
        return interesMora;
    }

    public void setInteresMora(double v) {
        interesMora = v;
    }

    public LocalDate getFechaVencimiento() {
        return vencimiento;
    }

    public void setFechaVencimiento(LocalDate v) {
        vencimiento = v;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate v) {
        fechaPago = v;
    }

    public boolean isPagada() {
        return pagada;
    }

    public void setPagada(boolean v) {
        pagada = v;
    }
}
