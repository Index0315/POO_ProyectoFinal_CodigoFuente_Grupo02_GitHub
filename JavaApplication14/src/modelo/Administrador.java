package modelo;

public class Administrador extends Empleado {

    public Administrador(String dni, String n, String a, String u, String c) {
        super(dni, n, a, u, c);
    }

    public String getRol() {
        return "Administrador";
    }
}
