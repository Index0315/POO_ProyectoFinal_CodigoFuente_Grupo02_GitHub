package avanceobra;

public class TorreObra {

    private String proyecto;
    private String torre;
    private PartidaObra[] partidas;
    private personal.Empleado ingeniero;

    public void setIngeniero(personal.Empleado ingeniero) {
        this.ingeniero = ingeniero;
    }
    public personal.Empleado getIngeniero() {
        return ingeniero;
    }

    public TorreObra(String proyecto, String torre) {
        this.proyecto = proyecto;
        this.torre = torre;
        partidas = new PartidaObra[]{
            new PartidaObra("Estructuras", 30),
            new PartidaObra("Albañilería", 25),
            new PartidaObra("Instalaciones", 20),
            new PartidaObra("Acabados", 25)
        };
    }

    public String getProyecto() {
        return proyecto;
    }

    public String getTorre() {
        return torre;
    }

    public PartidaObra[] getPartidas() {
        return partidas;
    }

    public PartidaObra buscarPartida(String nombre) {
        for (PartidaObra p : partidas) {
            if (p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
        }
        return null;
    }

    public double getAvancePonderado() {
        double avance = 0;
        for (PartidaObra p : partidas) {
            avance += p.getAporte();
        }
        return avance;
    }

    public boolean estaTerminada() {
        return getAvancePonderado() >= 100.0;
    }
}