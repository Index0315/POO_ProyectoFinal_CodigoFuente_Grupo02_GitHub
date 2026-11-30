package gestion;

import modelo.*;
import java.time.LocalDate;

public class Sistema {

    public Empleado[] empleados = new Empleado[100];
    public int nEmpleados;
    public Cliente[] clientes = new Cliente[300];
    public int nClientes;
    public Proyecto[] proyectos = new Proyecto[50];
    public int nProyectos;
    public Adicional[] adicionales = new Adicional[300];
    public int nAdicionales;
    public PaquetePromocional[] paquetes = new PaquetePromocional[100];
    public int nPaquetes;
    public Venta[] ventas = new Venta[500];
    public int nVentas;
    public Pago[] pagos = new Pago[1000];
    public int nPagos;
    public Comprobante[] comprobantes = new Comprobante[1000];
    public int nComprobantes;
    public ObservacionPostventa[] observaciones = new ObservacionPostventa[500];
    public int nObservaciones;
    private Empleado usuarioActual;

    public Sistema() {
        empleados[nEmpleados++] = new Administrador("00000001", "Administrador", "General", "admin", "admin123");
    }

    public Empleado autenticar(String u, String p) {
        for (int i = 0; i < nEmpleados; i++) {
            if (empleados[i].isActivo() && empleados[i].getUsuario().equals(u) && empleados[i].getContrasena().equals(p)) {
                usuarioActual = empleados[i];
                return usuarioActual;
            }
        }
        return null;
    }

    public Empleado getUsuarioActual() {
        return usuarioActual;
    }

    public boolean agregarEmpleado(Empleado e) {
        if (e == null || nEmpleados == empleados.length || buscarEmpleadoDni(e.getDni()) != null || buscarUsuario(e.getUsuario()) != null) {
            return false;
        }
        empleados[nEmpleados++] = e;
        return true;
    }

    public Empleado buscarEmpleadoDni(String dni) {
        for (int i = 0; i < nEmpleados; i++) {
            if (empleados[i].getDni().equals(dni)) {
                return empleados[i];
            }
        }
        return null;
    }

    public Empleado buscarUsuario(String u) {
        for (int i = 0; i < nEmpleados; i++) {
            if (empleados[i].getUsuario().equals(u)) {
                return empleados[i];
            }
        }
        return null;
    }

    public boolean agregarCliente(Cliente c) {
        if (c == null || nClientes == clientes.length || buscarCliente(c.getDni()) != null) {
            return false;
        }
        clientes[nClientes++] = c;
        return true;
    }

    public Cliente buscarCliente(String dni) {
        for (int i = 0; i < nClientes; i++) {
            if (clientes[i].getDni().equals(dni)) {
                return clientes[i];
            }
        }
        return null;
    }

    public boolean agregarProyecto(Proyecto p) {
        if (p == null || nProyectos == proyectos.length || buscarProyecto(p.getCodigo()) != null) {
            return false;
        }
        proyectos[nProyectos++] = p;
        return true;
    }

    public Proyecto buscarProyecto(String c) {
        for (int i = 0; i < nProyectos; i++) {
            if (proyectos[i].getCodigo().equalsIgnoreCase(c)) {
                return proyectos[i];
            }
        }
        return null;
    }

    public boolean agregarAdicional(Adicional a) {
        if (a == null || nAdicionales == adicionales.length) {
            return false;
        }
        for (int i = 0; i < nAdicionales; i++) {
            if (adicionales[i].getCodigo().equalsIgnoreCase(a.getCodigo())) {
                return false;
            }
        }
        adicionales[nAdicionales++] = a;
        return true;
    }

    public boolean agregarPaquete(PaquetePromocional p) {
        if (p == null || nPaquetes == paquetes.length) {
            return false;
        }
        paquetes[nPaquetes++] = p;
        return true;
    }

    public boolean registrarVenta(Venta v, int cuotas, LocalDate inicio) {
        if (v == null || nVentas == ventas.length || v.getUnidad() == null || v.getUnidad().getEstado() != EstadoUnidad.DISPONIBLE) {
            return false;
        }
        if (cuotas < 1 || cuotas > 24) {
            return false;
        }
        double precio = v.getUnidad().calcularPrecio() + v.calcularPrecioExtras();
        double min = 0;
        if (v.getModalidad() instanceof CreditoHipotecario) {
            min = precio * ((CreditoHipotecario) v.getModalidad()).getPorcentajeInicialMinimo();
        }
        if (v.getModalidad() instanceof CreditoMivivienda) {
            min = precio * ((CreditoMivivienda) v.getModalidad()).getPorcentajeInicialMinimo();
        }
        if (v.getModalidad() instanceof CompraContado) {
            min = precio;
        }
        if (v.getMontoInicial() < min) {
            return false;
        }
        double saldo = Math.max(0, precio - v.getMontoInicial() - v.getModalidad().calcularDescuento(v.getUnidad().calcularPrecio()));
        double mensual = saldo / cuotas;
        if (v.getCliente() == null || mensual > v.getCliente().getIngresoFamiliar() * 0.30) {
            return false;
        }
        if (!v.separar(inicio)) {
            return false;
        }
        v.setNumeroCuotas(cuotas);
        v.recalcularMontos();
        CronogramaPago cp = new CronogramaPago(cuotas);
        for (int i = 1; i <= cuotas; i++) {
            cp.agregarCuota(new Cuota(i, saldo / cuotas, inicio.plusMonths(i)));
        }
        v.setCronograma(cp);
        ventas[nVentas++] = v;
        return true;
    }

    public boolean firmarVenta(Venta v) {
        return v != null && v.isContratoFirmado() == false && v.firmarContrato();
    }

    public boolean registrarPago(Venta v, Cuota c, double monto, LocalDate fecha, String medio) {
        if (v == null || c == null || nPagos == pagos.length || monto <= 0) {
            return false;
        }
        double interes = c.getInteresMora();
        if (!c.registrarPago(fecha, monto)) {
            return false;
        }
        Pago p = new Pago(util.Correlativos.siguientePago(), v, monto, fecha, medio, c);
        pagos[nPagos++] = p;
        return true;
    }

    public void revisarSeparaciones(LocalDate hoy) {
        for (int i = 0; i < nVentas; i++) {
            Venta v = ventas[i];
            if (!v.isContratoFirmado() && v.getFechaSeparacion() != null && v.getFechaSeparacion().plusDays(15).isBefore(hoy) && v.getUnidad().getEstado() == EstadoUnidad.SEPARADA) {
                v.getUnidad().setEstado(EstadoUnidad.DISPONIBLE);
            }
        }
    }

    public int contarUnidades(EstadoUnidad estado) {
        int n = 0;
        for (int i = 0; i < nProyectos; i++) {
            for (int t = 0; t < proyectos[i].getCantidadTorres(); t++) {
                Torre torre = proyectos[i].getTorres()[t];
                for (int u = 0; u < torre.getCantidadUnidades(); u++) {
                    if (torre.getUnidades()[u].getEstado() == estado) {
                        n++;
                    }
                }
            }
        }
        return n;
    }
}
