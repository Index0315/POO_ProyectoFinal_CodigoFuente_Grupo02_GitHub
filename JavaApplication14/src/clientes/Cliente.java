package clientes;

public class Cliente {

    private String dni;
    private String nombres;
    private String apellidos;
    private String estadoCivil;
    private String nombresConyuge;
    private String dniConyuge;
    private String telefono;
    private String correo;
    private double ingresoMensualFamiliar;
    private ModalidadCompra modalidad;

    public Cliente(String dni, String nombres, String apellidos, String estadoCivil,
            String nombresConyuge, String dniConyuge, String telefono, String correo,
            double ingresoMensualFamiliar, ModalidadCompra modalidad) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.estadoCivil = estadoCivil;
        this.nombresConyuge = nombresConyuge;
        this.dniConyuge = dniConyuge;
        this.telefono = telefono;
        this.correo = correo;
        this.ingresoMensualFamiliar = ingresoMensualFamiliar;
        this.modalidad = modalidad;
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

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public String getNombresConyuge() {
        return nombresConyuge;
    }

    public String getDniConyuge() {
        return dniConyuge;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public double getIngresoMensualFamiliar() {
        return ingresoMensualFamiliar;
    }

    public ModalidadCompra getModalidad() {
        return modalidad;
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

    public void setEstadoCivil(String estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public void setNombresConyuge(String nombresConyuge) {
        this.nombresConyuge = nombresConyuge;
    }

    public void setDniConyuge(String dniConyuge) {
        this.dniConyuge = dniConyuge;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setIngresoMensualFamiliar(double ingreso) {
        this.ingresoMensualFamiliar = ingreso;
    }

    public void setModalidad(ModalidadCompra modalidad) {
        this.modalidad = modalidad;
    }

    public String nombreCompleto() {
        return nombres + " " + apellidos;
    }
    @Override
    public String toString() {
        return dni + " - " + nombreCompleto();
    }
}