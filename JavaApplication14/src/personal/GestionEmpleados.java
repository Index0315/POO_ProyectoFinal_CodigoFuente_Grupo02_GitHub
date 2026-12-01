/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;
import utilitario.Validaciones;
/**
 *
 * @author LOQ Lenovo
 */
public class GestionEmpleados {
    private Empleado[] empleados = new Empleado[100];
    private int cantidad = 0;

    public GestionEmpleados() {
        // Cuentas ficticias para la demostracion del proyecto.
        registrar(new Empleado("10000001", "Ana", "Demo", "admin", "123456",
                "Administrador", "", ""));
        registrar(new Empleado("10000002", "Luis", "Demo", "asesor", "111111",
                "Asesor Inmobiliario", "", ""));
        registrar(new Empleado("10000003", "Rosa", "Demo", "ingeniero", "222222",
                "Ingeniero Residente", "123456", "P001"));
    }

    public Empleado validarLogin(String usuario, String clave) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].getUsuario().equals(usuario)
                    && empleados[i].getClave().equals(clave)) {
                return empleados[i];
            }
        }
        return null;
    }

    public String validar(Empleado nuevo, int indice) {
        if (!Validaciones.tieneDigitos(nuevo.getDni(), 8)) {
            return "El DNI debe tener 8 digitos.";
        }
        if (nuevo.getNombres().isEmpty() || nuevo.getApellidos().isEmpty()
                || nuevo.getUsuario().isEmpty() || nuevo.getClave().isEmpty()) {
            return "Complete los campos obligatorios.";
        }
        if (!nuevo.getRol().equals("Administrador")
                && !nuevo.getRol().equals("Asesor Inmobiliario")
                && !nuevo.getRol().equals("Ingeniero Residente")) {
            return "Seleccione un cargo valido.";
        }
        if (nuevo.getRol().equals("Ingeniero Residente")
                && (!Validaciones.soloDigitos(nuevo.getCip()) || nuevo.getProyecto().isEmpty())) {
            return "Ingrese el CIP numerico y el proyecto del ingeniero.";
        }
        for (int i = 0; i < cantidad; i++) {
            if (i != indice) {
                if (empleados[i].getDni().equals(nuevo.getDni())) {
                    return "El DNI ya existe.";
                }
                if (empleados[i].getUsuario().equalsIgnoreCase(nuevo.getUsuario())) {
                    return "El usuario ya existe.";
                }
            }
        }
        return "";
    }

    public boolean registrar(Empleado empleado) {
        if (cantidad == empleados.length || !validar(empleado, -1).isEmpty()) {
            return false;
        }
        empleados[cantidad] = empleado;
        cantidad++;
        return true;
    }

    public boolean modificar(int indice, Empleado empleado) {
        if (indice < 0 || indice >= cantidad || !validar(empleado, indice).isEmpty()) {
            return false;
        }
        // Modifica el mismo objeto: conserva su relación con ventas y avances.
        Empleado actual = empleados[indice];
        actual.setDni(empleado.getDni());
        actual.setNombres(empleado.getNombres());
        actual.setApellidos(empleado.getApellidos());
        actual.setUsuario(empleado.getUsuario());
        actual.setClave(empleado.getClave());
        actual.setRol(empleado.getRol());
        actual.setCip(empleado.getCip());
        actual.setProyecto(empleado.getProyecto());
        return true;
    }

    public boolean eliminar(int indice) {
        if (indice < 0 || indice >= cantidad) {
            return false;
        }
        for (int i = indice; i < cantidad - 1; i++) {
            empleados[i] = empleados[i + 1];
        }
        cantidad--;
        empleados[cantidad] = null;
        return true;
    }

    public Empleado[] getEmpleados() {
        return empleados;
    }
    public int getCantidad() {
        return cantidad;
    }
}

