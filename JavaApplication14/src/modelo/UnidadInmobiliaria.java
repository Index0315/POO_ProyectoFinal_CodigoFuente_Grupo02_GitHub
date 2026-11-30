package modelo;

public abstract class UnidadInmobiliaria {

    private String codigo, descripcion;
    private int piso;
    private double area, precioBase;
    private EstadoUnidad estado = EstadoUnidad.DISPONIBLE;
    private Torre torre;
    private Cliente titular;

    public UnidadInmobiliaria(String codigo, String descripcion, int piso, double area, double precioBase) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.piso = piso;
        this.area = area;
        this.precioBase = precioBase;
    }

    public abstract double calcularPrecio();

    public boolean separar() {
        if (estado != EstadoUnidad.DISPONIBLE) {
            return false;
        }
        estado = EstadoUnidad.SEPARADA;
        return true;
    }

    public boolean vender(Cliente c) {
        if (estado != EstadoUnidad.DISPONIBLE && estado != EstadoUnidad.SEPARADA) {
            return false;
        }
        estado = EstadoUnidad.VENDIDA;
        titular = c;
        return true;
    }

    public boolean entregar() {
        if (estado != EstadoUnidad.VENDIDA) {
            return false;
        }
        estado = EstadoUnidad.ENTREGADA;
        return true;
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

    public int getPiso() {
        return piso;
    }

    public void setPiso(int v) {
        piso = v;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double v) {
        area = v;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double v) {
        precioBase = v;
    }

    public EstadoUnidad getEstado() {
        return estado;
    }

    public void setEstado(EstadoUnidad v) {
        estado = v;
    }

    public Torre getTorre() {
        return torre;
    }

    public void setTorre(Torre v) {
        torre = v;
    }

    public Cliente getClienteTitular() {
        return titular;
    }

    public void setClienteTitular(Cliente v) {
        titular = v;
    }

    public String toString() {
        return codigo + " - " + estado;
    }
}
