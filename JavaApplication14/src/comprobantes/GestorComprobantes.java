package comprobantes;

public class GestorComprobantes {

    private Comprobante[] comprobantes = new Comprobante[100];
    private int cantidad = 0;
    private int correlativo = 1;

    public Comprobante emitir(String tipo, String contrato, String cliente, String dni, double pago, String ruc, String razonSocial) {
        if (!(tipo.equals("Boleta") || tipo.equals("Factura"))) {
            return null;
        }
        if (contrato == null || contrato.trim().isEmpty() || cliente == null || cliente.trim().isEmpty() || dni == null || dni.trim().isEmpty() || pago <= 0) {
            return null;
        }
        if (tipo.equals("Factura") && (ruc == null || !ruc.matches("\\d{11}") || razonSocial == null || razonSocial.trim().isEmpty())) {
            return null;
        }
        if (cantidad == comprobantes.length) {
            ampliarArreglo();
        }
        String numero = String.format("C-%06d", correlativo++);
        Comprobante nuevo = new Comprobante(numero, tipo, contrato, cliente, dni, pago, ruc, razonSocial);
        comprobantes[cantidad++] = nuevo;
        return nuevo;
    }

    private void ampliarArreglo() {
        Comprobante[] nuevo = new Comprobante[comprobantes.length * 2];
        System.arraycopy(comprobantes, 0, nuevo, 0, comprobantes.length);
        comprobantes = nuevo;
    }

    public Comprobante[] getComprobantes() {
        Comprobante[] copia = new Comprobante[cantidad];
        System.arraycopy(comprobantes, 0, copia, 0, cantidad);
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
