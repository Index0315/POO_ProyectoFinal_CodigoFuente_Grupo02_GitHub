package util;

public class Correlativos {

    private static int venta = 1, pago = 1, comprobante = 1;

    public static String siguienteVenta() {
        return String.format("CON-%05d", venta++);
    }

    public static String siguientePago() {
        return String.format("PAG-%05d", pago++);
    }

    public static String siguienteComprobante() {
        return String.format("B001-%07d", comprobante++);
    }
}
