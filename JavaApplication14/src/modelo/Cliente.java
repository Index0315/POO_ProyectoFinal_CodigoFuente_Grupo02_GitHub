package modelo;

public class Cliente {

    private String dni, nombres, apellidos, telefono, correo, direccion;
    private double ingresoFamiliar;

    public Cliente(String dni, String nombres, String apellidos, String telefono, String correo, String direccion, double ingresoFamiliar) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.ingresoFamiliar = ingresoFamiliar;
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String v) {
        telefono = v;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String v) {
        correo = v;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String v) {
        direccion = v;
    }

    public double getIngresoFamiliar() {
        return ingresoFamiliar;
    }

    public void setIngresoFamiliar(double v) {
        ingresoFamiliar = v;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public String toString() {
        return dni + " - " + getNombreCompleto();
    }
}
