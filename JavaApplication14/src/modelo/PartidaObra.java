package modelo;

public class PartidaObra {

    private String codigo, nombre, descripcion;
    private double peso, porcentajeAvance;

    public PartidaObra(String c, String n, String d, double peso) {
        codigo = c;
        nombre = n;
        descripcion = d;
        this.peso = peso;
    }

    public boolean actualizarAvance(double p) {
        if (p < 0 || p > 100) {
            return false;
        }
        porcentajeAvance = p;
        return true;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        nombre = v;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        descripcion = v;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double v) {
        peso = v;
    }

    public double getPorcentajeAvance() {
        return porcentajeAvance;
    }

    public void setPorcentajeAvance(double v) {
        porcentajeAvance = v;
    }
}
