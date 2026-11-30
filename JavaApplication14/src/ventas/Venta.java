package ventas;

import clientes.Cliente;
import proyectosdepartamentos.Unidad;
import java.time.LocalDate;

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
    private double[] montosIngresos = new double[100];
    private LocalDate[] fechasIngresos = new LocalDate[100];
    private String[] conceptosIngresos = new String[100];
    private int cantidadIngresos;

    public Venta(String numeroContrato, Cliente cliente, Unidad unidad, double precioFinal,
            double cuotaInicial, int cantidadCuotas, double pagoSeparacion) {
        this.numeroContrato = numeroContrato;
        this.cliente = cliente;
        this.unidad = unidad;
        this.precioFinal = precioFinal;
        this.cuotaInicial = cuotaInicial;
        this.cantidadCuotas = cantidadCuotas;
        this.pagoSeparacion = pagoSeparacion;
        this.fechaSeparacion = LocalDate.now();
        this.vencimientoSeparacion = fechaSeparacion.plusDays(15);
        this.estado = "Separada";
        this.saldo = Math.max(0, precioFinal - cuotaInicial);
        this.cronograma = new Cuota[24];
        this.cantidadCronograma = 0;
        this.historial = "Venta creada y unidad separada: " + fechaSeparacion + "\n";
        registrarIngreso(pagoSeparacion, fechaSeparacion, "Pago de separación");
        generarCronograma();
        unidad.setEstado("Separada");
    }

    private void generarCronograma() {
        double monto = cantidadCuotas > 0 ? saldo / cantidadCuotas : 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            cronograma[cantidadCronograma++] = new Cuota(i + 1, monto, fechaSeparacion.plusMonths(i + 1));
        }
    }

    public boolean firmarContrato(double pago) {
        if (!estado.equals("Separada")) {
            return false;
        }
        if (pago < cuotaInicial) {
            return false;
        }
        estado = "Contrato Firmado";
        unidad.setEstado("Vendida");
        historial += "Contrato firmado. Pago inicial registrado: " + pago + "\n";
        registrarIngreso(pago, LocalDate.now(), "Cuota inicial");
        return true;
    }

    public boolean registrarPagoCuota(int numero, double monto) {
        if (estado.equals("Desistida") || estado.equals("Entregada") || !estado.equals("Contrato Firmado") && !estado.equals("En Morosidad")) {
            return false;
        }
        if (numero < 1 || numero > cantidadCronograma || monto <= 0) {
            return false;
        }
        Cuota cuota = cronograma[numero - 1];
        if (cuota.isPagada() || monto > cuota.getMonto() - cuota.getPagado() + 0.01) {
            return false;
        }
        cuota.registrarPago(monto);
        saldo = Math.max(0, saldo - monto);
        historial += "Pago cuota " + numero + ": " + monto + " (" + LocalDate.now() + ")\n";
        registrarIngreso(monto, LocalDate.now(), "Pago cuota " + numero);
        return true;
    }

    public void actualizarMorosidad(LocalDate hoy) {
        if (estado.equals("Desistida") || estado.equals("Entregada")) {
            return;
        }
        if (estado.equals("Separada") && hoy.isAfter(vencimientoSeparacion)) {
            desistir("Separación vencida sin firma");
        }
        int vencidas = 0;
        for (int i = 0; i < cantidadCronograma; i++) {
            if (!cronograma[i].isPagada() && cronograma[i].getFechaVencimiento().isBefore(hoy)) {
                vencidas++;
            }
        }
        if (vencidas >= 3 && (estado.equals("Contrato Firmado") || estado.equals("En Morosidad"))) {
            estado = "En Morosidad";
            historial += "Venta marcada En Morosidad por tres cuotas vencidas.\n";
        }
    }

    public void desistir(String motivo) {
        if (estado.equals("Entregada") || estado.equals("Desistida")) {
            return;
        }
        estado = "Desistida";
        unidad.setEstado("Disponible");
        historial += "Venta desistida: " + motivo + " (" + LocalDate.now() + ")\n";
    }

    public boolean entregar(boolean torreAl100) {
        if ((!estado.equals("Contrato Firmado") && !estado.equals("En Morosidad"))
                || estado.equals("Desistida") || estado.equals("Entregada") || !torreAl100 || saldo > 0.01) {
            return false;
        }
        estado = "Entregada";
        unidad.setEstado("Entregada");
        historial += "Unidad entregada: " + LocalDate.now() + "\n";
        return true;
    }


    public void registrarIngreso(double monto, LocalDate fecha, String concepto) {
        if (monto <= 0 || cantidadIngresos >= montosIngresos.length) return;
        montosIngresos[cantidadIngresos] = monto;
        fechasIngresos[cantidadIngresos] = fecha;
        conceptosIngresos[cantidadIngresos] = concepto;
        cantidadIngresos++;
    }

    public int getCantidadIngresos() { return cantidadIngresos; }
    public double getMontoIngreso(int i) { return montosIngresos[i]; }
    public LocalDate getFechaIngreso(int i) { return fechasIngresos[i]; }
    public String getConceptoIngreso(int i) { return conceptosIngresos[i]; }

    public int contarCuotasVencidas(LocalDate hoy) {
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
