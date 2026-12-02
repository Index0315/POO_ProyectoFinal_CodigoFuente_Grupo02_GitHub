package ventas;

import java.time.LocalDate;

public class Cuota {

    private int numero;
    private double monto;
    private LocalDate fechaVencimiento;
    private double pagado;
    private boolean pagada;
    // Supuesto del ejercicio: interes simple del 1% por cada 30 dias de atraso.
    private static final double TASA_MENSUAL = 0.01;
    private LocalDate fechaUltimoPago;

    public double calcularInteres(LocalDate hoy) {
        if (pagada || !hoy.isAfter(fechaVencimiento)) return 0;
        LocalDate desde = fechaVencimiento;
        if (fechaUltimoPago.isAfter(desde)) desde = fechaUltimoPago;
        long dias = hoy.toEpochDay() - desde.toEpochDay();
        if (dias <= 0) return 0;
        return Math.round((monto - pagado) * TASA_MENSUAL * dias / 30.0 * 100) / 100.0;
    }

    public Cuota(int numero, double monto, LocalDate fecha) {
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fecha;
        fechaUltimoPago = fecha;
        pagado = 0;
        pagada = monto == 0;
    }

    public void registrarPago(double cantidad) {
        if (!utilitario.Validaciones.montoValido(cantidad) || cantidad <= 0
                || cantidad > Math.round((monto - pagado) * 100) / 100.0) {
            return;
        }
        pagado = Math.round((pagado + cantidad) * 100) / 100.0;
        fechaUltimoPago = LocalDate.now();
        if (pagado >= monto) {
            pagada = true;
        }
    }

    public int getNumero() {
        return numero;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public double getPagado() {
        return pagado;
    }

    public boolean isPagada() {
        return pagada;
    }
}
