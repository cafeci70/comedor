package com.ejemplo.comedor.core.utils;

import java.util.Locale;

/**
 * Utilidades de formateo de fechas para comunicación con la API.
 */
public final class DateUtils {

    private DateUtils() {
    }

    /**
     * Formatea una fecha de calendario (mes base cero) como {@code YYYY-MM-DD}
     * compatible con columnas DATE de MySQL.
     */
    public static String formatIsoDate(int year, int monthZeroBased, int dayOfMonth) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth);
    }
}
