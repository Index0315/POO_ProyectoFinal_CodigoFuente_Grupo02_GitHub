package modelo;

public abstract class Empleado {

    private String dni, nombres, apellidos, usuario, contrasena;
    private boolean activo = true;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    public abstract String getRol();

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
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

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String v) {
        usuario = v;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String v) {
        contrasena = v;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean v) {
        activo = v;
    }

    public String toString() {
        return dni + " - " + getNombreCompleto() + " (" + getRol() + ")";
    }
}
