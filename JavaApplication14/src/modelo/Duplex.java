package modelo;

public class Duplex extends UnidadInmobiliaria {

    private int dormitorios, banos;
    private double factor, areaSegundoNivel;

    public Duplex(String c, String d, int p, double a, double base, int dorm, int banos, double factor, double area2) {
        super(c, d, p, a, base);
        this.dormitorios = dorm;
        this.banos = banos;
        this.factor = factor;
        areaSegundoNivel = area2;
    }

    public double calcularPrecio() {
        return (getArea() + areaSegundoNivel) * getPrecioBase() * factor;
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

    public double getAreaSegundoNivel() {
        return areaSegundoNivel;
    }

    public void setAreaSegundoNivel(double v) {
        areaSegundoNivel = v;
    }
}
