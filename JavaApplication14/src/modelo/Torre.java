package modelo;

public class Torre {

    private String codigo, nombre;
    private int pisos;
    private Proyecto proyecto;
    private UnidadInmobiliaria[] unidades;
    private int nu;
    private PartidaObra[] partidas;
    private int np;

    public Torre(String codigo, String nombre, int pisos, int capUnidades, int capPartidas) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.pisos = pisos;
        unidades = new UnidadInmobiliaria[Math.max(1, capUnidades)];
        partidas = new PartidaObra[Math.max(1, capPartidas)];
    }

    public boolean agregarUnidad(UnidadInmobiliaria u) {
        if (u == null || nu == unidades.length) {
            return false;
        }
        for (int i = 0; i < nu; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(u.getCodigo())) {
                return false;
            }
        }
        unidades[nu++] = u;
        u.setTorre(this);
        return true;
    }

    public UnidadInmobiliaria buscarUnidad(String c) {
        for (int i = 0; i < nu; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(c)) {
                return unidades[i];
            }
        }
        return null;
    }

    public boolean agregarPartida(PartidaObra p) {
        if (p == null || np == partidas.length) {
            return false;
        }
        partidas[np++] = p;
        return true;
    }

    public double calcularAvance() {
        double sum = 0, pesos = 0;
        for (int i = 0; i < np; i++) {
            sum += partidas[i].getPeso() * partidas[i].getPorcentajeAvance();
            pesos += partidas[i].getPeso();
        }
        return pesos == 0 ? 0 : sum / pesos;
    }

    public boolean estaTerminada() {
        return calcularAvance() >= 100;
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

    public int getCantidadPisos() {
        return pisos;
    }

    public void setCantidadPisos(int v) {
        pisos = v;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto v) {
        proyecto = v;
    }

    public UnidadInmobiliaria[] getUnidades() {
        return unidades;
    }

    public int getCantidadUnidades() {
        return nu;
    }

    public PartidaObra[] getPartidas() {
        return partidas;
    }

    public int getCantidadPartidas() {
        return np;
    }
}
