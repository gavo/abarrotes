package util;

import java.math.BigDecimal;

/**
 * Utilidad con métodos de validación reutilizables para entradas de usuario.
 */
public final class Validador {

    private Validador() {
    }

    /**
     * Verifica que una cadena no sea nula ni esté vacía tras eliminar espacios.
     */
    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    /**
     * Intenta convertir un texto a entero positivo (> 0).
     */
    public static int parsearEnteroPositivo(String texto, String nombreCampo) {
        if (!esTextoValido(texto)) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor que cero.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero válido.");
        }
    }

    /**
     * Intenta convertir un texto a entero no negativo (>= 0).
     */
    public static int parsearEnteroNoNegativo(String texto, String nombreCampo) {
        if (!esTextoValido(texto)) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede ser negativo.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero válido.");
        }
    }

    /**
     * Intenta convertir un texto a BigDecimal positivo (> 0).
     */
    public static BigDecimal parsearDecimalPositivo(String texto, String nombreCampo) {
        if (!esTextoValido(texto)) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor que cero.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un monto numérico válido.");
        }
    }
}
