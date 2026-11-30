package modelo;

import java.time.LocalDate;

public class AvanceObra {

    private Torre torre;
    private IngenieroResidente ingeniero;
    private LocalDate fecha;
    private double porcentaje;
    private String observacion;

    public AvanceObra(Torre t, IngenieroResidente i, LocalDate f, double p, String o) {
        torre = t;
        ingeniero = i;
        fecha = f;
        porcentaje = p;
        observacion = o;
    }

    public Torre getTorre() {
        return torre;
    }

    public void setTorre(Torre v) {
        torre = v;
    }

    public IngenieroResidente getIngeniero() {
        return ingeniero;
    }

    public void setIngeniero(IngenieroResidente v) {
        ingeniero = v;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate v) {
        fecha = v;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double v) {
        porcentaje = v;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String v) {
        observacion = v;
    }
}
