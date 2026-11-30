package modelo;

import java.time.LocalDate;

public class Venta {

    private String codigoContrato;
    private Cliente cliente;
    private UnidadInmobiliaria unidad;
    private ModalidadCompra modalidad;
    private Copropietario[] copropietarios;
    private int nc;
    private Adicional[] adicionales;
    private int na;
    private PaquetePromocional[] paquetes;
    private int np;
    private double montoInicial, precioTotal, descuento, montoFinanciado;
    private int numeroCuotas;
    private CronogramaPago cronograma;
    private Empleado asesor;
    private LocalDate fecha, fechaSeparacion;
    private boolean contratoFirmado;

    public Venta(String codigo, Cliente cliente, UnidadInmobiliaria unidad, ModalidadCompra modalidad, int capCo, int capAd, int capPa, Empleado asesor, LocalDate fecha) {
        codigoContrato = codigo;
        this.cliente = cliente;
        this.unidad = unidad;
        this.modalidad = modalidad;
        copropietarios = new Copropietario[Math.max(1, capCo)];
        adicionales = new Adicional[Math.max(1, capAd)];
        paquetes = new PaquetePromocional[Math.max(1, capPa)];
        this.asesor = asesor;
        this.fecha = fecha;
    }

    public boolean agregarCopropietario(Copropietario c) {
        if (c == null || nc == copropietarios.length) {
            return false;
        }
        copropietarios[nc++] = c;
        return true;
    }

    public boolean agregarAdicional(Adicional a) {
        if (a == null || na == adicionales.length) {
            return false;
        }
        adicionales[na++] = a;
        return true;
    }

    public boolean agregarPaquete(PaquetePromocional p) {
        if (p == null || np == paquetes.length) {
            return false;
        }
        paquetes[np++] = p;
        return true;
    }

    public double calcularPrecioExtras() {
        double s = 0;
        for (int i = 0; i < na; i++) {
            s += adicionales[i].getPrecio();
        }
        for (int i = 0; i < np; i++) {
            s += paquetes[i].getPrecioPromocional();
        }
        return s;
    }

    public void recalcularMontos() {
        double pu = unidad == null ? 0 : unidad.calcularPrecio();
        precioTotal = pu + calcularPrecioExtras();
        descuento = modalidad == null ? 0 : modalidad.calcularDescuento(pu);
        montoFinanciado = modalidad == null ? 0 : modalidad.calcularMontoFinanciado(precioTotal - descuento, montoInicial);
    }

    public boolean separar(LocalDate f) {
        if (unidad == null || !unidad.separar()) {
            return false;
        }
        fechaSeparacion = f;
        return true;
    }

    public boolean firmarContrato() {
        if (unidad == null || montoInicial <= 0) {
            return false;
        }
        if (unidad.vender(cliente)) {
            contratoFirmado = true;
            return true;
        }
        return false;
    }

    public String getCodigoContrato() {
        return codigoContrato;
    }

    public void setCodigoContrato(String v) {
        codigoContrato = v;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente v) {
        cliente = v;
    }

    public UnidadInmobiliaria getUnidad() {
        return unidad;
    }

    public void setUnidad(UnidadInmobiliaria v) {
        unidad = v;
    }

    public ModalidadCompra getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadCompra v) {
        modalidad = v;
    }

    public Copropietario[] getCopropietarios() {
        return copropietarios;
    }

    public int getCantidadCopropietarios() {
        return nc;
    }

    public Adicional[] getAdicionales() {
        return adicionales;
    }

    public int getCantidadAdicionales() {
        return na;
    }

    public PaquetePromocional[] getPaquetes() {
        return paquetes;
    }

    public int getCantidadPaquetes() {
        return np;
    }

    public double getMontoInicial() {
        return montoInicial;
    }

    public void setMontoInicial(double v) {
        montoInicial = v;
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getMontoFinanciado() {
        return montoFinanciado;
    }

    public int getNumeroCuotas() {
        return numeroCuotas;
    }

    public void setNumeroCuotas(int v) {
        numeroCuotas = v;
    }

    public CronogramaPago getCronograma() {
        return cronograma;
    }

    public void setCronograma(CronogramaPago v) {
        cronograma = v;
    }

    public Empleado getAsesor() {
        return asesor;
    }

    public void setAsesor(Empleado v) {
        asesor = v;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate v) {
        fecha = v;
    }

    public LocalDate getFechaSeparacion() {
        return fechaSeparacion;
    }

    public void setFechaSeparacion(LocalDate v) {
        fechaSeparacion = v;
    }

    public boolean isContratoFirmado() {
        return contratoFirmado;
    }

    public void setContratoFirmado(boolean v) {
        contratoFirmado = v;
    }
}
