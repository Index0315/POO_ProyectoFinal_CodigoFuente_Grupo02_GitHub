package modelo;

public class PaquetePromocional {

    private String codigo, nombre, descripcion;
    private Adicional[] componentes;
    private int n, stock;
    private double precioPromocional;

    public PaquetePromocional(String c, String n, String d, int cap, double precio, int stock) {
        codigo = c;
        nombre = n;
        descripcion = d;
        componentes = new Adicional[Math.max(1, cap)];
        precioPromocional = precio;
        this.stock = stock;
    }

    public boolean agregarAdicional(Adicional a) {
        if (a == null || n == componentes.length) {
            return false;
        }
        componentes[n++] = a;
        return true;
    }

    public boolean reducirStock() {
        if (stock <= 0) {
            return false;
        }
        stock--;
        return true;
    }

    public void aumentarStock(int v) {
        if (v > 0) {
            stock += v;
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

    public Adicional[] getAdicionales() {
        return componentes;
    }

    public int getCantidadAdicionales() {
        return n;
    }

    public double getPrecioPromocional() {
        return precioPromocional;
    }

    public void setPrecioPromocional(double v) {
        precioPromocional = v;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int v) {
        stock = v;
    }
}
