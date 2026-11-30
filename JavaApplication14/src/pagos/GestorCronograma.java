package pagos;

import ventas.Venta;
import ventas.Cuota;
import java.time.LocalDate;
import ventas.VentanaVentas;

/** Consulta y registra pagos sobre las mismas ventas del módulo Ventas. */
public class GestorCronograma {
    private VentanaVentas fuenteVentas;

    public GestorCronograma() { this(null); }
    public GestorCronograma(VentanaVentas ventas) { fuenteVentas = ventas; }

    public Venta buscarVenta(String contrato) {
        return fuenteVentas == null ? null : fuenteVentas.buscarContrato(contrato);
    }
    public Venta[] getVentas() { return fuenteVentas == null ? new Venta[0] : fuenteVentas.getVentas(); }
    public int getCantidad() { return getVentas().length; }
    public boolean registrarPago(String contrato, int numeroCuota, double monto) {
        Venta venta = buscarVenta(contrato);
        return venta != null && venta.registrarPagoCuota(numeroCuota, monto);
    }
    public void actualizarEstados(LocalDate fecha) {
        Venta[] ventas = getVentas();
        for (Venta venta : ventas) venta.actualizarMorosidad(fecha);
    }
    public double calcularTotalPagado(Venta venta) {
        double total = 0;
        Cuota[] cuotas = venta.getCronograma();
        for (int i = 0; i < venta.getCantidadCronograma(); i++) total += cuotas[i].getPagado();
        return total;
    }
}
