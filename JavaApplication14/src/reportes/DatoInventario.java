package reportes;

public class DatoInventario {

    private String proyecto, torre;
    private int disponibles, separadas, vendidas, entregadas;

    public DatoInventario(String proyecto, String torre, int disponibles, int separadas, int vendidas, int entregadas) {
        this.proyecto = proyecto;
        this.torre = torre;
        this.disponibles = disponibles;
        this.separadas = separadas;
        this.vendidas = vendidas;
        this.entregadas = entregadas;
    }

    public String getProyecto() {
        return proyecto;
    }

    public String getTorre() {
        return torre;
    }

    public int getDisponibles() {
        return disponibles;
    }

    public int getSeparadas() {
        return separadas;
    }

    public int getVendidas() {
        return vendidas;
    }

    public int getEntregadas() {
        return entregadas;
    }

    public int getTotal() {
        return disponibles + separadas + vendidas + entregadas;
    }

    public double getPorcentajeVendido() {
        if (getTotal() == 0) {
            return 0;
        }
        return (vendidas + entregadas) * 100.0 / getTotal();
    }
}

