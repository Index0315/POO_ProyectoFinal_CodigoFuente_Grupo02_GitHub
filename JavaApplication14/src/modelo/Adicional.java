package modelo;

public class Adicional {

    private String codigo, nombre, descripcion;
    private double precio;
    private int stock;
    private Proyecto proyecto;

    public Adicional(String c, String n, String d, double precio, int stock, Proyecto p) {
        codigo = c;
        nombre = n;
        descripcion = d;
        this.precio = precio;
        this.stock = stock;
        proyecto = p;
    }

    public boolean reducirStock(int cantidad) {
        if (cantidad <= 0 || cantidad > stock) {
            return false;
        }
        stock -= cantidad;
        return true;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad > 0) {
            stock += cantidad;
        }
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

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double v) {
        precio = v;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int v) {
        stock = v;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto v) {
        proyecto = v;
    }

    public String toString() {
        return codigo + " - " + nombre;
    }
}
