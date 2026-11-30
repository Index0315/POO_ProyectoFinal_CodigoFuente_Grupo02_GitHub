package modelo;

public class Penthouse extends UnidadInmobiliaria {

    private int dormitorios, banos;
    private double factor, areaTerraza;

    public Penthouse(String c, String d, int p, double a, double base, int dorm, int banos, double factor, double terraza) {
        super(c, d, p, a, base);
        this.dormitorios = dorm;
        this.banos = banos;
        this.factor = factor;
        areaTerraza = terraza;
    }

    public double calcularPrecio() {
        return (getArea() + areaTerraza * .5) * getPrecioBase() * factor;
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

    public double getAreaTerraza() {
        return areaTerraza;
    }

    public void setAreaTerraza(double v) {
        areaTerraza = v;
    }
}
