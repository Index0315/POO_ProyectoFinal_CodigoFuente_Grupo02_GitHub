package modelo;

public class Flat extends UnidadInmobiliaria {

    private int dormitorios, banos;
    private double factor;

    public Flat(String c, String d, int p, double a, double base, int dorm, int banos, double factor) {
        super(c, d, p, a, base);
        this.dormitorios = dorm;
        this.banos = banos;
        this.factor = factor;
    }

    public double calcularPrecio() {
        return getArea() * getPrecioBase() * factor;
    }

    public int getDormitorios() {
        return dormitorios;
    }

    public void setDormitorios(int v) {
        dormitorios = v;
    }

    public int getBanos() {
        return banos;
    }

    public void setBanos(int v) {
        banos = v;
    }

    public double getFactorPrecio() {
        return factor;
    }

    public void setFactorPrecio(double v) {
        factor = v;
    }
}
