package ventas;

import java.time.LocalDate;

public class Cuota {

    private int numero;
    private double monto;
    private LocalDate fechaVencimiento;
    private double pagado;
    private boolean pagada;

    public Cuota(int numero, double monto, LocalDate fecha) {
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fecha;
        pagado = 0;
        pagada = false;
    }

    public void registrarPago(double cantidad) {
        pagado += cantidad;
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
