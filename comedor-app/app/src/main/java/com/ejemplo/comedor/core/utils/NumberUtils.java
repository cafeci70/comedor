package com.ejemplo.comedor.core.utils;

/**
 * Utilidades de conversión numérica segura.
 */
public final class NumberUtils {

    private NumberUtils() {
    }

    /**
     * Convierte de forma segura una cadena a entero, devolviendo {@code defaultValue}
     * si es nula, vacía o no tiene formato numérico válido.
     */
    public static int parseIntOrDefault(String value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
