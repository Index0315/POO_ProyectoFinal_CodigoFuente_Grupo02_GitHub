package proyectosdepartamentos;

public class Penthouse extends Unidad {

    // Supuestos editables: 10% premium por vista y 15% por azotea privada.
    private static final double RECARGO_VISTA = 0.10;
    private static final double RECARGO_AZOTEA = 0.15;

    public Penthouse(String codigo, String torre, int piso, double areaTechada, double areaLibre,
            int dormitorios, String vista, double precioBaseM2, String estado) {
        super(codigo, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public double calcularPrecio() {
        double precio = getAreaTechada() * getPrecioBaseM2();
        double recargo = 0;
        if (getVista().equalsIgnoreCase("Exterior")) {
            recargo += precio * RECARGO_VISTA;
        }
        if (getAreaLibre() > 0) {
            recargo += precio * RECARGO_AZOTEA;
        }
        return precio + recargo;
    }

    @Override
    public String getTipo() {
        return "Penthouse";
    }
}
