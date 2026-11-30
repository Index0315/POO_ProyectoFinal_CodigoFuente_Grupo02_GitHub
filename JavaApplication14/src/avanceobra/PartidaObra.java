package avanceobra;

public class PartidaObra {

    private String nombre;
    private double porcentaje;
    private double peso;

    public PartidaObra(String nombre, double peso) {
        this.nombre = nombre;
        this.peso = peso;
        this.porcentaje = 0;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public double getPeso() {
        return peso;
    }

    public void setPorcentaje(double porcentaje) {
        if (porcentaje >= 0 && porcentaje <= 100) {
            this.porcentaje = porcentaje;
        }
    }

    public double getAporte() {
        return porcentaje * peso / 100.0;
    }
}
