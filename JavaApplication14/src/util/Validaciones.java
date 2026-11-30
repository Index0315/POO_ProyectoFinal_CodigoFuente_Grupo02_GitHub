package util;

public class Validaciones {

    public static boolean texto(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean dni(String s) {
        return s != null && s.matches("\\d{8}");
    }

    public static boolean correo(String s) {
        return s != null && s.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    public static boolean positivo(double n) {
        return n > 0;
    }

    public static boolean rango(double n, double min, double max) {
        return n >= min && n <= max;
    }
}
