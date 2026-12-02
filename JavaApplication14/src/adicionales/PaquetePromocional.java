package adicionales;

public class PaquetePromocional {

    private String nombre;
    private String codigoProyecto;
    private Adicional[] adicionalesIncluidos;
    private int cantidadAdicionales;
    private double precioPromocional;

    public PaquetePromocional(String nombre, String codigoProyecto, Adicional[] adicionales, double precioPromocional) {
        this.nombre = nombre;
        this.codigoProyecto = codigoProyecto;
        this.adicionalesIncluidos = new Adicional[20];
        this.cantidadAdicionales = 0;
        if (adicionales != null) {
            for (int i = 0; i < adicionales.length && i < this.adicionalesIncluidos.length; i++) {
                if (adicionales[i] != null) {
                    this.adicionalesIncluidos[this.cantidadAdicionales] = adicionales[i];
                    this.cantidadAdicionales++;
                }
            }
        }
        this.precioPromocional = precioPromocional;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public double getPrecioPromocional() {
        return precioPromocional;
    }

    public int getCantidadAdicionales() {
        return cantidadAdicionales;
    }

    public Adicional[] getAdicionalesIncluidos() {
        return adicionalesIncluidos;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCodigoProyecto(String codigoProyecto) {
        this.codigoProyecto = codigoProyecto;
    }

    public void setPrecioPromocional(double precioPromocional) {
        this.precioPromocional = precioPromocional;
    }

    public String getDetalleAdicionales() {
        String texto = "";
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (i > 0) {
                texto += ", ";
            }
            texto += adicionalesIncluidos[i].getNombre();
        }
        return texto;
    }

    public boolean contieneAdicional(Adicional adicional) {
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (adicionalesIncluidos[i] == adicional) {
                return true;
            }
        }
        return false;
    }
    @Override
    public String toString() {
        return nombre + " - S/ " + precioPromocional + " (" + getDetalleAdicionales() + ")";
    }
}