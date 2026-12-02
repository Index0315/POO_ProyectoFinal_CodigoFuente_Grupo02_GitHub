package adicionales;

public class Adicional {

    private String codigo;
    private String nombre;
    private double precio;
    private int cantidadDisponible;
    private int cantidadReservada;
    private String codigoProyecto;

    public Adicional(String codigo, String nombre, double precio, int cantidadDisponible, String codigoProyecto) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
        this.codigoProyecto = codigoProyecto;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public void setCodigoProyecto(String codigoProyecto) {
        this.codigoProyecto = codigoProyecto;
    }

    public int getCantidadReservada() {
        return cantidadReservada;
    }

    public void reservar() {
        cantidadDisponible--;
        cantidadReservada++;
    }

    public void liberar() {
        cantidadDisponible++;
        cantidadReservada--;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " | S/ " + precio + " | Stock: " + cantidadDisponible;
    }
}
