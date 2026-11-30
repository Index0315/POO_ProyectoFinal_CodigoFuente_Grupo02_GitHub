package proyectosdepartamentos;

public class Flat extends Unidad {

    // Supuesto editable: recargo del 2% por cada piso desde el quinto.
    private static final double RECARGO_POR_PISO = 0.02;

    public Flat(String codigo, String torre, int piso, double areaTechada, double areaLibre,
            int dormitorios, String vista, double precioBaseM2, String estado) {
        super(codigo, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public double calcularPrecio() {
        double precio = getAreaTechada() * getPrecioBaseM2();
        if (getPiso() >= 5) {
            precio = precio + precio * RECARGO_POR_PISO * (getPiso() - 4);
        }
        return precio;
    }

    @Override
    public String getTipo() {
        return "Flat";
    }
}
