package modelo;

import java.time.LocalDate;

public class ObservacionPostventa {

    private String codigo, descripcion, estado, responsable;
    private UnidadInmobiliaria unidad;
    private LocalDate fechaRegistro, fechaSolucion;

    public ObservacionPostventa(String c, String d, UnidadInmobiliaria u, LocalDate f, String r) {
        codigo = c;
        descripcion = d;
        unidad = u;
        fechaRegistro = f;
        responsable = r;
        estado = "Pendiente";
    }

    public void marcarResuelta(LocalDate f) {
        estado = "Resuelta";
        fechaSolucion = f;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        descripcion = v;
    }

    public UnidadInmobiliaria getUnidad() {
        return unidad;
    }

    public void setUnidad(UnidadInmobiliaria v) {
        unidad = v;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate v) {
        fechaRegistro = v;
    }

    public LocalDate getFechaSolucion() {
        return fechaSolucion;
    }

    public void setFechaSolucion(LocalDate v) {
        fechaSolucion = v;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String v) {
        estado = v;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String v) {
        responsable = v;
    }
}
