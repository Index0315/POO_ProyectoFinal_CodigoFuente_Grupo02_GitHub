/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;

/**
 *
 * @author LOQ Lenovo
 */
public class Empleado {
    private String dni;
    private String nombres;
    private String apellidos;
    private String usuario;
    private String clave;
    private String rol;
    private String cip;
    private String proyecto;

    public Empleado(String dni, String nombres, String apellidos, String usuario,
            String clave, String rol, String cip, String proyecto) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
        this.cip = cip;
        this.proyecto = proyecto;
    }

    public String getDni() {
        return dni;
    }
    public String getNombres() {
        return nombres;
    }
    public String getApellidos() {
        return apellidos;
    }
    public String getUsuario() {
        return usuario;
    }
    public String getClave() {
        return clave;
    }
    public String getRol() {
        return rol;
    }
    public String getCip() {
        return cip;
    }
    public String getProyecto() {
        return proyecto;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public void setCip(String cip) {
        this.cip = cip;
    }

    public void setProyecto(String proyecto) {
        this.proyecto = proyecto;
    }

    public String nombreCompleto() {
        return nombres + " " + apellidos;
    }
}

