package modelo;

public class IngenieroResidente extends Empleado {

    private String cip;
    private Proyecto proyectoAsignado;

    public IngenieroResidente(String dni, String n, String a, String u, String c, String cip, Proyecto p) {
        super(dni, n, a, u, c);
        this.cip = cip;
        proyectoAsignado = p;
    }

    public String getRol() {
        return "Ingeniero Residente";
    }

    public String getCip() {
        return cip;
    }

    public void setCip(String v) {
        cip = v;
    }

    public Proyecto getProyectoAsignado() {
        return proyectoAsignado;
    }

    public void setProyectoAsignado(Proyecto v) {
        proyectoAsignado = v;
    }
}
