package modelo;

public class Proyecto {

    private String codigo, nombre, direccion, descripcion;
    private Torre[] torres;
    private int n;

    public Proyecto(String codigo, String nombre, String direccion, String descripcion, int capacidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.descripcion = descripcion;
        torres = new Torre[Math.max(1, capacidad)];
    }

    public boolean agregarTorre(Torre t) {
        if (t == null || n == torres.length) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            if (torres[i].getCodigo().equalsIgnoreCase(t.getCodigo())) {
                return false;
            }
        }
        torres[n++] = t;
        t.setProyecto(this);
        return true;
    }

    public Torre buscarTorre(String c) {
        for (int i = 0; i < n; i++) {
            if (torres[i].getCodigo().equalsIgnoreCase(c)) {
                return torres[i];
            }
        }
        return null;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        nombre = v;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String v) {
        direccion = v;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        descripcion = v;
    }

    public Torre[] getTorres() {
        return torres;
    }

    public int getCantidadTorres() {
        return n;
    }

    public String toString() {
        return codigo + " - " + nombre;
    }
}
