package ventas;

import clientes.Cliente;
import proyectosdepartamentos.Unidad;
import java.time.LocalDate;
import utilitario.Validaciones;

public class Venta {

    private String numeroContrato;
    private Cliente cliente;
    private Unidad unidad;
    private double cuotaInicial;
    private int cantidadCuotas;
    private double saldo;
    private double precioFinal;
    private double pagoSeparacion;
    private LocalDate fechaSeparacion;
    private LocalDate vencimientoSeparacion;
    private String estado;
    private Cuota[] cronograma;
    private int cantidadCronograma;
    private String historial;
    private DetalleVenta detalle;
    private personal.Empleado asesor;
    private String codigoProyecto = "";
    public String getCodigoProyecto() {
        return codigoProyecto;
    }
    public void setCodigoProyecto(String codigo) {
        codigoProyecto = codigo;
    }
    private double montoBanco;
    private boolean bancoPagado;
    private double interesUltimoPago;
    private double precioUnidadNeto, precioAdicionalesNeto, precioPaquetesNeto;

    public void setDesglose(double unidad, double adicionales, double paquetes) {
        precioUnidadNeto = unidad;
        precioAdicionalesNeto = adicionales;
        precioPaquetesNeto = paquetes;
    }

    public double getPrecioUnidadNeto() {
        return precioUnidadNeto;
    }
    public double getPrecioAdicionalesNeto() {
        return precioAdicionalesNeto;
    }
    public double getPrecioPaquetesNeto() {
        return precioPaquetesNeto;
    }
    public double getInteresUltimoPago() {
        return interesUltimoPago;
    }

    public double interesPendiente() {
        if (!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad")) return 0;
        double total = 0;
        for (int i = 0; i < cantidadCronograma; i++) total += cronograma[i].calcularInteres(LocalDate.now());
        return total;
    }

    public double totalCapitalPagado() {
        double total = 0;
        for (int i = 0; i < cantidadIngresos; i++) {
            if (!conceptosIngresos[i].equals("Interes moratorio")) total += montosIngresos[i];
        }
        return total;
    }


    public DetalleVenta getDetalle() {
        return detalle;
    }
    public void setDetalle(DetalleVenta detalle) {
        this.detalle = detalle;
    }
    public personal.Empleado getAsesor() {
        return asesor;
    }
    public void setAsesor(personal.Empleado asesor) {
        this.asesor = asesor;
    }
    public double getMontoBanco() {
        return montoBanco;
    }
    public boolean isBancoPagado() {
        return bancoPagado;
    }

    public boolean registrarDesembolso() {
        if ((!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad"))
                || montoBanco <= 0 || bancoPagado) return false;
        bancoPagado = true;
        saldo = Math.max(0, redondear(saldo - montoBanco));
        registrarIngreso(montoBanco, LocalDate.now(), "Desembolso del banco");
        historial += "Desembolso bancario: " + montoBanco + "\n";
        return true;
    }

    private double[] montosIngresos = new double[100];
    private LocalDate[] fechasIngresos = new LocalDate[100];
    private String[] conceptosIngresos = new String[100];
    private int cantidadIngresos;

    public Venta(String numeroContrato, Cliente cliente, Unidad unidad, double precioFinal,
            double cuotaInicial, int cantidadCuotas, double pagoSeparacion) {
        this(numeroContrato, cliente, unidad, precioFinal, cuotaInicial, cantidadCuotas, pagoSeparacion, 0);
    }

    public Venta(String numeroContrato, Cliente cliente, Unidad unidad, double precioFinal,
            double cuotaInicial, int cantidadCuotas, double pagoSeparacion, double montoBanco) {
        // La ventana valida los datos antes de crear la venta; el constructor también se protege.
        if (cliente == null || unidad == null || !unidad.getEstado().equals("Disponible")) {
            throw new IllegalArgumentException("Cliente o unidad no válidos.");
        }
        if (!Validaciones.montoValido(precioFinal) || precioFinal <= 0
                || !Validaciones.montoValido(cuotaInicial) || cuotaInicial > precioFinal
                || !Validaciones.montoValido(pagoSeparacion) || pagoSeparacion <= 0
                || pagoSeparacion > cuotaInicial || cantidadCuotas < 1 || cantidadCuotas > 24
                || !Validaciones.montoValido(montoBanco)
                || montoBanco > redondear(precioFinal - cuotaInicial)) {
            throw new IllegalArgumentException("Importes o número de cuotas no válidos.");
        }
        this.montoBanco = montoBanco;
        this.numeroContrato = numeroContrato;
        this.cliente = cliente;
        this.unidad = unidad;
        this.precioFinal = precioFinal;
        precioUnidadNeto = precioFinal;
        this.cuotaInicial = cuotaInicial;
        this.cantidadCuotas = cantidadCuotas;
        this.pagoSeparacion = pagoSeparacion;
        this.fechaSeparacion = LocalDate.now();
        this.vencimientoSeparacion = fechaSeparacion.plusDays(15);
        this.estado = "Separada";
        // Saldo de las cuotas, luego de cubrir la cuota inicial (incluye la separacion).
        this.saldo = Math.max(0, redondear(precioFinal - cuotaInicial));
        this.cronograma = new Cuota[24];
        this.cantidadCronograma = 0;
        this.historial = "Venta creada y unidad separada: " + fechaSeparacion + "\n";
        registrarIngreso(pagoSeparacion, fechaSeparacion, "Pago de separación");
        generarCronograma();
        unidad.setEstado("Separada");
    }

    private double redondear(double monto) {
        return Math.round(monto * 100) / 100.0;
    }

    private void generarCronograma() {
        double deudaDirecta = Math.max(0, redondear(saldo - montoBanco));
        double mensual = Math.floor(deudaDirecta * 100 / cantidadCuotas) / 100.0;
        for (int i = 0; i < cantidadCuotas; i++) {
            double monto = mensual;
            if (i == cantidadCuotas - 1) monto = deudaDirecta - mensual * (cantidadCuotas - 1);
            monto = Math.round(monto * 100) / 100.0;
            cronograma[cantidadCronograma] = new Cuota(i + 1, monto, fechaSeparacion.plusMonths(i + 1));
            cantidadCronograma++;
        }
    }

    public boolean firmarContrato(double pago) {
        if (!estado.equals("Separada")) {
            return false;
        }
        actualizarMorosidad(LocalDate.now());
        if (!estado.equals("Separada")) return false;
        double falta = redondear(cuotaInicial - pagoSeparacion);
        if (!Validaciones.montoValido(pago) || Math.round(pago * 100) != Math.round(falta * 100)) {
            return false;
        }
        estado = "Contrato Firmado";
        unidad.setEstado("Vendida");
        historial += "Contrato firmado. Pago inicial registrado: " + pago + "\n";
        registrarIngreso(pago, LocalDate.now(), "Cuota inicial");
        return true;
    }

    public boolean puedePagarCuota(int numero, double monto) {
        if (!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad")) {
            return false;
        }
        if (numero < 1 || numero > cantidadCronograma || !Validaciones.montoValido(monto) || monto <= 0) {
            return false;
        }
        Cuota cuota = cronograma[numero - 1];
        double pendiente = redondear(cuota.getMonto() - cuota.getPagado());
        if (cuota.isPagada() || monto > pendiente) {
            return false;
        }
        return true;
    }

    public boolean registrarPagoCuota(int numero, double monto) {
        if (!puedePagarCuota(numero, monto)) {
            return false;
        }
        Cuota cuota = cronograma[numero - 1];
        interesUltimoPago = cuota.calcularInteres(LocalDate.now());
        cuota.registrarPago(monto);
        saldo = Math.max(0, redondear(saldo - monto));
        historial += "Pago cuota " + numero + ": " + monto + " (" + LocalDate.now() + ")\n";
        registrarIngreso(monto, LocalDate.now(), "Pago cuota " + numero);
        if (interesUltimoPago > 0) {
            registrarIngreso(interesUltimoPago, LocalDate.now(), "Interes moratorio");
        }
        actualizarMorosidad(LocalDate.now());
        return true;
    }

    public void actualizarMorosidad(LocalDate hoy) {
        if (estado.equals("Desistida") || estado.equals("Entregada")) {
            return;
        }
        if (estado.equals("Separada") && hoy.isAfter(vencimientoSeparacion)) {
            desistir("Separación vencida sin firma");
            return;
        }
        int vencidas = 0;
        for (int i = 0; i < cantidadCronograma; i++) {
            if (!cronograma[i].isPagada() && cronograma[i].getFechaVencimiento().isBefore(hoy)) {
                vencidas++;
            }
        }
        if (vencidas >= 3 && (estado.equals("Contrato Firmado") || estado.equals("En Morosidad"))) {
            if (!estado.equals("En Morosidad")) {
                estado = "En Morosidad";
                historial += "Venta marcada En Morosidad por tres cuotas vencidas.\n";
            }
        } else if (estado.equals("En Morosidad")) {
            estado = "Contrato Firmado";
            historial += "Morosidad regularizada.\n";
        }
    }

    public void desistir(String motivo) {
        if (!estado.equals("Separada")) {
            return;
        }
        estado = "Desistida";
        unidad.setEstado("Disponible");
        if (detalle != null) detalle.liberar();
        historial += "Venta desistida: " + motivo + " (" + LocalDate.now() + ")\n";
    }

    public boolean entregar(boolean torreAl100) {
        if ((!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad"))
                || !torreAl100 || redondear(saldo) > 0 || interesPendiente() > 0) {
            return false;
        }
        estado = "Entregada";
        unidad.setEstado("Entregada");
        historial += "Unidad entregada: " + LocalDate.now() + "\n";
        return true;
    }


    public void registrarIngreso(double monto, LocalDate fecha, String concepto) {
        if (monto <= 0) return;
        if (cantidadIngresos == montosIngresos.length) {
            double[] nuevosMontos = new double[montosIngresos.length * 2];
            LocalDate[] nuevasFechas = new LocalDate[nuevosMontos.length];
            String[] nuevosConceptos = new String[nuevosMontos.length];
            for (int i = 0; i < cantidadIngresos; i++) {
                nuevosMontos[i] = montosIngresos[i];
                nuevasFechas[i] = fechasIngresos[i];
                nuevosConceptos[i] = conceptosIngresos[i];
            }
            montosIngresos = nuevosMontos;
            fechasIngresos = nuevasFechas;
            conceptosIngresos = nuevosConceptos;
        }
        montosIngresos[cantidadIngresos] = monto;
        fechasIngresos[cantidadIngresos] = fecha;
        conceptosIngresos[cantidadIngresos] = concepto;
        cantidadIngresos++;
    }

    public int getCantidadIngresos() {
        return cantidadIngresos;
    }
    public double getMontoIngreso(int i) {
        return montosIngresos[i];
    }
    public LocalDate getFechaIngreso(int i) {
        return fechasIngresos[i];
    }
    public String getConceptoIngreso(int i) {
        return conceptosIngresos[i];
    }

    public int contarCuotasVencidas(LocalDate hoy) {
        if (!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad")) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < cantidadCronograma; i++) {
            if (!cronograma[i].isPagada() && cronograma[i].getFechaVencimiento().isBefore(hoy)) {
                n++;
            }
        }
        return n;
    }

    public String getNumeroContrato() {
        return numeroContrato;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Unidad getUnidad() {
        return unidad;
    }

    public double getCuotaInicial() {
        return cuotaInicial;
    }

    public int getCantidadCuotas() {
        return cantidadCuotas;
    }

    public double getSaldo() {
        if (estado.equals("Desistida")) {
            return 0;
        }
        if (estado.equals("Separada")) {
            return redondear(precioFinal - pagoSeparacion);
        }
        return saldo;
    }

    public double getPrecioFinal() {
        return precioFinal;
    }

    public double getPagoSeparacion() {
        return pagoSeparacion;
    }

    public LocalDate getFechaSeparacion() {
        return fechaSeparacion;
    }

    public LocalDate getVencimientoSeparacion() {
        return vencimientoSeparacion;
    }

    public String getEstado() {
        return estado;
    }

    public Cuota[] getCronograma() {
        return cronograma;
    }

    public int getCantidadCronograma() {
        return cantidadCronograma;
    }

    public String getHistorial() {
        return historial;
    }
}

