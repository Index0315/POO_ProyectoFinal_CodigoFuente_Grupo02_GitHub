package reportes;

import java.time.LocalDate;

public class GestorReportes {

    private DatoInventario[] inventario = new DatoInventario[100];
    private DatoProductividad[] productividad = new DatoProductividad[100];
    private DatoMorosidad[] morosidad = new DatoMorosidad[100];
    private DatoIngreso[] ingresos = new DatoIngreso[300];
    private int nInventario, nProductividad, nMorosidad, nIngresos;

    public boolean agregarInventario(DatoInventario d) {
        if (nInventario == inventario.length) {
            return false;
        }
        inventario[nInventario] = d;
        nInventario++;
        return true;
    }

    public boolean agregarProductividad(DatoProductividad d) {
        if (nProductividad == productividad.length) {
            return false;
        }
        productividad[nProductividad] = d;
        nProductividad++;
        return true;
    }

    public boolean agregarMorosidad(DatoMorosidad d) {
        if (nMorosidad == morosidad.length) {
            return false;
        }
        morosidad[nMorosidad] = d;
        nMorosidad++;
        return true;
    }

    public boolean agregarIngreso(DatoIngreso d) {
        if (nIngresos == ingresos.length) {
            return false;
        }
        ingresos[nIngresos] = d;
        nIngresos++;
        return true;
    }

    public DatoInventario[] getInventario() {
        return inventario;
    }

    public int getNInventario() {
        return nInventario;
    }

    public DatoProductividad[] getProductividad() {
        return productividad;
    }

    public int getNProductividad() {
        return nProductividad;
    }

    public DatoMorosidad[] getMorosidad() {
        return morosidad;
    }

    public int getNMorosidad() {
        return nMorosidad;
    }

    public DatoIngreso[] getIngresos() {
        return ingresos;
    }

    public int getNIngresos() {
        return nIngresos;
    }

    public double totalMorosidad() {
        double t = 0;
        for (int i = 0; i < nMorosidad; i++) {
            t += morosidad[i].getMontoAdeudado();
        }
        return t;
    }

    public double totalIngresos(LocalDate desde, LocalDate hasta) {
        double t = 0;
        for (int i = 0; i < nIngresos; i++) {
            if (!ingresos[i].getFecha().isBefore(desde) && !ingresos[i].getFecha().isAfter(hasta)) {
                t += ingresos[i].getMonto();
            }
        }
        return t;
    }
}
