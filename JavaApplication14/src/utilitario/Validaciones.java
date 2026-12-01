/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utilitario;

/**
 *
 * @author LOQ Lenovo
 */
public class Validaciones {
    // Recorre el texto y comprueba que cada carácter sea un número.
    public static boolean soloDigitos(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (letra < '0' || letra > '9') {
                return false;
            }
        }
        return true;
    }

    public static boolean tieneDigitos(String texto, int cantidad) {
        return soloDigitos(texto) && texto.length() == cantidad;
    }

    // Validación sencilla de formato, no comprueba si el correo existe.
    public static boolean correoValido(String correo) {
        if (correo == null || correo.isEmpty()) {
            return false;
        }
        int arroba = correo.indexOf('@');
        int punto = correo.lastIndexOf('.');
        return arroba > 0 && punto > arroba + 1 && punto < correo.length() - 1
                && arroba == correo.lastIndexOf('@') && !correo.contains(" ");
    }

    // Evita NaN, infinito y cantidades con más de dos decimales.
    public static boolean montoValido(double monto) {
        if (!Double.isFinite(monto) || monto < 0 || monto > Long.MAX_VALUE / 100.0) {
            return false;
        }
        double centavos = monto * 100;
        return Math.abs(centavos - Math.round(centavos)) < 0.000001;
    }
}

