package modelo;

import java.time.LocalDate;

public class CronogramaPago {

    private Cuota[] cuotas;
    private int n;

    public CronogramaPago(int cantidad) {
        cuotas = new Cuota[Math.max(1, cantidad)];
    }

    public boolean agregarCuota(Cuota c) {
        if (c == null || n == cuotas.length) {
            return false;
        }
        cuotas[n++] = c;
        return true;
    }

    public double getSaldoPendiente() {
        double s = 0;
        for (int i = 0; i < n; i++) {
            if (!cuotas[i].isPagada()) {
                s += cuotas[i].getMonto() + cuotas[i].getInteresMora();
            }
        }
        return s;
    }

    public int contarCuotasVencidas(LocalDate fecha) {
        int x = 0;
        for (int i = 0; i < n; i++) {
            if (cuotas[i].estaVencida(fecha)) {
                x++;
            }
        }
        return x;
    }

    public Cuota[] getCuotas() {
        return cuotas;
    }

    public int getCantidadCuotas() {
        return n;
    }
}
