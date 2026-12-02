package proyectosdepartamentos;

public abstract class Unidad {

    private String codigo;
    private String torre;
    private int piso;
    private double areaTechada;
    private double areaLibre;
    private int dormitorios;
    private String vista;
    private double precioBaseM2;
    private String estado;

    public Unidad(String codigo, String torre, int piso, double areaTechada, double areaLibre,
            int dormitorios, String vista, double precioBaseM2, String estado) {
        this.codigo = codigo;
        this.torre = torre;
        this.piso = piso;
        this.areaTechada = areaTechada;
        this.areaLibre = areaLibre;
        this.dormitorios = dormitorios;
        this.vista = vista;
        this.precioBaseM2 = precioBaseM2;
        this.estado = estado;
    }

    public abstract double calcularPrecio();

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getTorre() {
        return torre;
    }

    public int getPiso() {
        return piso;
    }

    public double getAreaTechada() {
        return areaTechada;
    }

    public double getAreaLibre() {
        return areaLibre;
    }

    public int getDormitorios() {
        return dormitorios;
    }

    public String getVista() {
        return vista;
    }

    public double getPrecioBaseM2() {
        return precioBaseM2;
    }

    public String getEstado() {
        return estado;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setTorre(String torre) {
        this.torre = torre;
    }

    public void setPiso(int piso) {
        this.piso = piso;
    }

    public void setAreaTechada(double areaTechada) {
        this.areaTechada = areaTechada;
    }

    public void setAreaLibre(double areaLibre) {
        this.areaLibre = areaLibre;
    }

    public void setDormitorios(int dormitorios) {
        this.dormitorios = dormitorios;
    }

    public void setVista(String vista) {
        this.vista = vista;
    }

    public void setPrecioBaseM2(double precioBaseM2) {
        this.precioBaseM2 = precioBaseM2;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    @Override
    public String toString() {
        return codigo + " / Torre " + torre + " / " + getTipo() + " / S/ " + String.format("%.2f", calcularPrecio());
    }
}
