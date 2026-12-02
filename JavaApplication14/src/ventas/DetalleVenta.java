package ventas;

import adicionales.Adicional;
import adicionales.PaquetePromocional;
import clientes.Cliente;

// Datos elegidos por el asesor para una venta.
public class DetalleVenta {
    private Cliente[] copropietarios;
    private Adicional[] adicionales;
    private PaquetePromocional[] paquetes;
    private Adicional[] productosReservados;
    private double precioAdicionales;
    private double precioPaquetes;
    private boolean reservado;

    public DetalleVenta(Cliente[] copropietarios, Adicional[] adicionales,
            PaquetePromocional[] paquetes) {
        this.copropietarios = copropietarios;
        this.adicionales = adicionales;
        this.paquetes = paquetes;
        int cantidad = adicionales.length;
        for (PaquetePromocional p : paquetes) cantidad += p.getCantidadAdicionales();
        productosReservados = new Adicional[cantidad];
        int pos = 0;
        for (Adicional a : adicionales) {
            productosReservados[pos] = a;
            pos++;
            precioAdicionales += a.getPrecio();
        }
        for (PaquetePromocional p : paquetes) {
            precioPaquetes += p.getPrecioPromocional();
            for (int i = 0; i < p.getCantidadAdicionales(); i++) {
                productosReservados[pos] = p.getAdicionalesIncluidos()[i];
                pos++;
            }
        }
    }

    public String validarStock() {
        for (Adicional a : productosReservados) {
            int cantidad = 0;
            for (Adicional otro : productosReservados) {
                if (a == otro) cantidad++;
            }
            if (cantidad > a.getCantidadDisponible()) {
                return "Stock insuficiente de " + a.getNombre() + ". Se necesitan " + cantidad;
            }
        }
        return "";
    }

    public void reservar() {
        if (!reservado) {
            for (Adicional a : productosReservados) a.reservar();
            reservado = true;
        }
    }

    public void liberar() {
        if (reservado) {
            for (Adicional a : productosReservados) a.liberar();
            reservado = false;
        }
    }

    public boolean contieneCliente(Cliente cliente) {
        for (Cliente c : copropietarios) {
            if (c == cliente) {
                return true;
            }
        }
        return false;
    }

    public double getPrecioAdicionales() {
        return precioAdicionales;
    }
    public double getPrecioPaquetes() {
        return precioPaquetes;
    }
    public String resumen() {
        String texto = "Copropietarios: ";
        for (Cliente c : copropietarios) texto += c.getDni() + " - " + c.nombreCompleto() + "; ";
        texto += "\nAdicionales: ";
        for (Adicional a : adicionales) texto += a.getNombre() + "; ";
        texto += "\nPaquetes: ";
        for (PaquetePromocional p : paquetes) texto += p.getNombre() + "; ";
        return texto;
    }
}
