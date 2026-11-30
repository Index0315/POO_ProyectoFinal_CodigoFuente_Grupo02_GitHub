package proyectosdepartamentos;

public class Proyecto {

    private String codigo;
    private String nombre;
    private String direccion;
    private String distrito;
    private int cantidadTorres;
    private int pisosPorTorre;
    private String fechaEntrega;
    private Unidad[] unidades;
    private int cantidadUnidades;

    public Proyecto(String codigo, String nombre, String direccion, String distrito,
            int cantidadTorres, int pisosPorTorre, String fechaEntrega) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
        this.cantidadTorres = cantidadTorres;
        this.pisosPorTorre = pisosPorTorre;
        this.fechaEntrega = fechaEntrega;
        unidades = new Unidad[200];
        cantidadUnidades = 0;
    }

    public boolean agregarUnidad(Unidad unidad) {
        if (cantidadUnidades >= unidades.length || buscarUnidad(unidad.getCodigo()) != null) {
            return false;
        }
        unidades[cantidadUnidades] = unidad;
        cantidadUnidades++;
        return true;
    }

    public Unidad buscarUnidad(String codigo) {
        for (int i = 0; i < cantidadUnidades; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(codigo)) {
                return unidades[i];
            }
        }
        return null;
    }

    public boolean eliminarUnidad(String codigo) {
        for (int i = 0; i < cantidadUnidades; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(codigo)) {
                for (int j = i; j < cantidadUnidades - 1; j++) {
                    unidades[j] = unidades[j + 1];
                }
                unidades[cantidadUnidades - 1] = null;
                cantidadUnidades--;
                return true;
            }
        }
        return false;
    }

    public Unidad[] getUnidades() {
        return unidades;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getDistrito() {
        return distrito;
    }

    public int getCantidadTorres() {
        return cantidadTorres;
    }

    public int getPisosPorTorre() {
        return pisosPorTorre;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setDistrito(String distrito) {
        this.distrito = distrito;
    }

    public void setCantidadTorres(int cantidadTorres) {
        this.cantidadTorres = cantidadTorres;
    }

    public void setPisosPorTorre(int pisosPorTorre) {
        this.pisosPorTorre = pisosPorTorre;
    }

    public void setFechaEntrega(String fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }
}
