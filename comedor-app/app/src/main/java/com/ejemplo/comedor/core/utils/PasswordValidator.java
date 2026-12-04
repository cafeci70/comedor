package com.ejemplo.comedor.core.utils;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/**
 * Validaciones compartidas para cambio de contraseña y restablecimiento con código temporal (OTP).
 */
public final class PasswordValidator {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 64;
    private static final Pattern OTP_PATTERN = Pattern.compile("^\\d{6}$");

    private PasswordValidator() {
    }

    /**
     * Valida la longitud de una clave contando puntos de código Unicode completos.
     */
    @Nullable
    public static String validatePolicy(@Nullable String password) {
        String safe = password != null ? password.trim() : "";
        int length = safe.codePointCount(0, safe.length());
        if (length < MIN_PASSWORD_LENGTH) {
            return "La clave debe tener al menos " + MIN_PASSWORD_LENGTH + " caracteres.";
        }
        if (length > MAX_PASSWORD_LENGTH) {
            return "La clave no puede superar los " + MAX_PASSWORD_LENGTH + " caracteres.";
        }
        return null;
    }

    /**
     * Valida los campos de cambio voluntario de clave por un usuario autenticado.
     */
    @Nullable
    public static String validatePasswordChange(@Nullable String claveActual,
                                                @Nullable String claveNueva,
                                                @Nullable String claveConfirmar) {
        String actual = claveActual != null ? claveActual.trim() : "";
        String nueva = claveNueva != null ? claveNueva.trim() : "";
        String confirmar = claveConfirmar != null ? claveConfirmar.trim() : "";

        if (actual.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
            return "Completa todos los campos.";
        }
        if (!nueva.equals(confirmar)) {
            return "La confirmación de la nueva clave no coincide.";
        }
        String policyError = validatePolicy(nueva);
        if (policyError != null) {
            return policyError;
        }
        if (nueva.equals(actual)) {
            return "La nueva clave debe ser diferente a la actual.";
        }
        return null;
    }

    /**
     * Valida los campos de recuperación de clave con código temporal de 6 dígitos emitido por Admin.
     */
    @Nullable
    public static String validateRecovery(@Nullable String codigo,
                                          @Nullable String otp,
                                          @Nullable String claveNueva,
                                          @Nullable String claveConfirmar) {
        String cod = codigo != null ? codigo.trim() : "";
        String pin = otp != null ? otp.trim() : "";
        String nueva = claveNueva != null ? claveNueva.trim() : "";
        String confirmar = claveConfirmar != null ? claveConfirmar.trim() : "";

        if (cod.isEmpty() || pin.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
            return "Completa todos los campos.";
        }
        if (!OTP_PATTERN.matcher(pin).matches()) {
            return "El código temporal debe tener exactamente 6 dígitos.";
        }
        if (!nueva.equals(confirmar)) {
            return "La confirmación de la nueva clave no coincide.";
        }
        return validatePolicy(nueva);
    }
}
