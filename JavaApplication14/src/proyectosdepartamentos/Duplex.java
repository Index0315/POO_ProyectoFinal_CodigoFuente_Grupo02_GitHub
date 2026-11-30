package proyectosdepartamentos;

public class Duplex extends Unidad {

    public Duplex(String codigo, String torre, int piso, double areaTechada, double areaLibre,
            int dormitorios, String vista, double precioBaseM2, String estado) {
        super(codigo, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public double calcularPrecio() {
        // El area libre se considera terraza y se valoriza al 50% del precio base por m2.
        return (getAreaTechada() * getPrecioBaseM2()) + (getAreaLibre() * getPrecioBaseM2() * 0.50);
    }

    @Override
    public String getTipo() {
        return "Dúplex";
    }
}
