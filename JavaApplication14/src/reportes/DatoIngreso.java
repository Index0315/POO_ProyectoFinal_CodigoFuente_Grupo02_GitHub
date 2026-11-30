package reportes;

import java.time.LocalDate;

public class DatoIngreso {

    private LocalDate fecha;
    private String proyecto, unidad, concepto;
    private double monto;

    public DatoIngreso(LocalDate fecha, String proyecto, String unidad, String concepto, double monto) {
        this.fecha = fecha;
        this.proyecto = proyecto;
        this.unidad = unidad;
        this.concepto = concepto;
        this.monto = monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getProyecto() {
        return proyecto;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getConcepto() {
        return concepto;
    }

    public double getMonto() {
        return monto;
    }
}
