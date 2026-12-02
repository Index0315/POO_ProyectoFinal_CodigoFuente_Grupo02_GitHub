package comprobantes;

import utilitario.Validaciones;

public class GestorComprobantes {

    private Comprobante[] comprobantes = new Comprobante[100];
    private int cantidad = 0;
    private int correlativo = 1;

    public Comprobante emitir(String tipo, String contrato, String cliente, String dni, double pago, String ruc, String razonSocial) {
        return emitir(tipo, contrato, cliente, dni, pago, 0, ruc, razonSocial);
    }

    public Comprobante emitir(String tipo, String contrato, String cliente, String dni, double pago,
            double interes, String ruc, String razonSocial) {
        if (!Double.isFinite(pago) || !Double.isFinite(interes) || interes < 0) return null;
        if (!(tipo.equals("Boleta") || tipo.equals("Factura"))) {
            return null;
        }
        if (contrato == null || contrato.trim().isEmpty() || cliente == null || cliente.trim().isEmpty() || dni == null || dni.trim().isEmpty() || pago <= 0) {
            return null;
        }
        if (tipo.equals("Factura") && (ruc == null || !Validaciones.tieneDigitos(ruc, 11) || razonSocial == null || razonSocial.trim().isEmpty())) {
            return null;
        }
        if (cantidad == comprobantes.length) {
            ampliarArreglo();
        }
        String numero = String.format("C-%06d", correlativo++);
        Comprobante nuevo = new Comprobante(numero, tipo, contrato, cliente, dni, pago, interes, ruc, razonSocial);
        comprobantes[cantidad] = nuevo;
        cantidad++;
        return nuevo;
    }

    private void ampliarArreglo() {
        Comprobante[] nuevo = new Comprobante[comprobantes.length * 2];
        for (int i = 0; i < comprobantes.length; i++) {
            nuevo[i] = comprobantes[i];
        }
        comprobantes = nuevo;
    }

    public Comprobante[] getComprobantes() {
        Comprobante[] copia = new Comprobante[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = comprobantes[i];
        }
        return copia;
    }

    public int getCantidad() {
        return cantidad;
    }

    public Comprobante buscarNumero(String numero) {
        for (int i = 0; i < cantidad; i++) {
            if (comprobantes[i].getNumero().equalsIgnoreCase(numero)) {
                return comprobantes[i];
            }
        }
        return null;
    }
}