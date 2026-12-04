package com.ejemplo.comedor.core.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utilidades de conversión y formateo numérico decimal para montos y enteros.
 */
public final class NumberUtils {

    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^-?\\d+(?:\\.\\d{1,2})?$");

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

    /**
     * Parsea una cadena decimal monetaria de hasta 2 decimales (acepta '.' o ','),
     * devolviendo null si el formato no es válido.
     */
    @Nullable
    public static BigDecimal parseDecimalOrNull(@Nullable String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().replace(',', '.');
        if (!DECIMAL_PATTERN.matcher(normalized).matches()) {
            return null;
        }
        try {
            return new BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Convierte de forma segura una cadena decimal a {@code double}.
     */
    public static double parseDoubleOrDefault(@Nullable String value, double defaultValue) {
        BigDecimal parsed = parseDecimalOrNull(value);
        if (parsed != null) {
            return parsed.doubleValue();
        }
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Formatea un monto con 2 decimales y punto separador para envío HTTP o lectura numérica.
     */
    @NonNull
    public static String formatDecimalPlain(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    /**
     * Formatea un monto en soles con exactamente 2 decimales (ejemplo: {@code S/ 12.50}).
     */
    @NonNull
    public static String formatMoney(double value) {
        return "S/ " + formatDecimalPlain(value);
    }

    /**
     * Formatea una cadena numérica de saldo en soles con 2 decimales (ejemplo: {@code S/ 12.50}).
     */
    @NonNull
    public static String formatMoney(@Nullable String value) {
        return formatMoney(parseDoubleOrDefault(value, 0.0));
    }
}
