package modelo;

public class AsesorInmobiliario extends Empleado {

    private double comision;

    public AsesorInmobiliario(String dni, String n, String a, String u, String c, double comision) {
        super(dni, n, a, u, c);
        this.comision = comision;
    }

    public String getRol() {
        return "Asesor";
    }

    public double getComision() {
        return comision;
    }

    public void setComision(double v) {
        comision = v;
    }
}
