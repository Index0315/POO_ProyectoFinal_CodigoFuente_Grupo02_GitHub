package reportes;

public class DatoProductividad {

    private String empleado, rol, proyecto;
    private int ventasCerradas;
    private double montoVendido, avanceObra;

    public DatoProductividad(String empleado, String rol, String proyecto, int ventasCerradas, double montoVendido, double avanceObra) {
        this.empleado = empleado;
        this.rol = rol;
        this.proyecto = proyecto;
        this.ventasCerradas = ventasCerradas;
        this.montoVendido = montoVendido;
        this.avanceObra = avanceObra;
    }

    public String getEmpleado() {
        return empleado;
    }

    public String getRol() {
        return rol;
    }

    public String getProyecto() {
        return proyecto;
    }

    public int getVentasCerradas() {
        return ventasCerradas;
    }

    public double getMontoVendido() {
        return montoVendido;
    }

    public double getAvanceObra() {
        return avanceObra;
    }
}
