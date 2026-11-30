package modelo;

public class Copropietario {

    private String dni, nombres, apellidos;
    private double porcentaje;

    public Copropietario(String dni, String n, String a, double porcentaje) {
        this.dni = dni;
        nombres = n;
        apellidos = a;
        this.porcentaje = porcentaje;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String v) {
        dni = v;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String v) {
        nombres = v;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String v) {
        apellidos = v;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double v) {
        porcentaje = v;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
