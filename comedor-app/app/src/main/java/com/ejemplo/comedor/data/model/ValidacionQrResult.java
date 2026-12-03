package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

/**
 * Respuesta estructurada al validar o canjear un ticket QR en puerta de comedor.
 */
public final class ValidacionQrResult {

    private final boolean ok;
    @NonNull
    private final String codigoEstado;
    @NonNull
    private final String mensaje;
    @NonNull
    private final String turnoLabel;
    @NonNull
    private final String horaInicio;
    @NonNull
    private final String horaFin;
    @NonNull
    private final String validadoHora;
    @NonNull
    private final String alumnoNombre;
    @NonNull
    private final String alumnoCodigo;
    @NonNull
    private final String alumnoBeca;
    @NonNull
    private final String menuNombre;

    public ValidacionQrResult(boolean ok,
                              @NonNull String codigoEstado,
                              @NonNull String mensaje,
                              @NonNull String turnoLabel,
                              @NonNull String horaInicio,
                              @NonNull String horaFin,
                              @NonNull String validadoHora,
                              @NonNull String alumnoNombre,
                              @NonNull String alumnoCodigo,
                              @NonNull String alumnoBeca,
                              @NonNull String menuNombre) {
        this.ok = ok;
        this.codigoEstado = codigoEstado;
        this.mensaje = mensaje;
        this.turnoLabel = turnoLabel;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.validadoHora = validadoHora;
        this.alumnoNombre = alumnoNombre;
        this.alumnoCodigo = alumnoCodigo;
        this.alumnoBeca = alumnoBeca;
        this.menuNombre = menuNombre;
    }

    public boolean isOk() {
        return ok;
    }

    @NonNull
    public String getCodigoEstado() {
        return codigoEstado;
    }

    @NonNull
    public String getMensaje() {
        return mensaje;
    }

    @NonNull
    public String getTurnoLabel() {
        return turnoLabel;
    }

    @NonNull
    public String getHoraInicio() {
        return horaInicio;
    }

    @NonNull
    public String getHoraFin() {
        return horaFin;
    }

    @NonNull
    public String getValidadoHora() {
        return validadoHora;
    }

    @NonNull
    public String getAlumnoNombre() {
        return alumnoNombre;
    }

    @NonNull
    public String getAlumnoCodigo() {
        return alumnoCodigo;
    }

    @NonNull
    public String getAlumnoBeca() {
        return alumnoBeca;
    }

    @NonNull
    public String getMenuNombre() {
        return menuNombre;
    }

    @NonNull
    public static ValidacionQrResult fromJson(@NonNull JSONObject root) {
        JSONObject alumno = root.optJSONObject("alumno");
        return new ValidacionQrResult(
                root.optBoolean("ok", false),
                optSafe(root, "codigo_estado", "ERROR"),
                optSafe(root, "mensaje", ""),
                optSafe(root, "turno_label", optSafe(root, "turno", "")),
                optSafe(root, "hora_inicio", ""),
                optSafe(root, "hora_fin", ""),
                optSafe(root, "validado_hora", ""),
                alumno != null ? optSafe(alumno, "nombre_completo", "") : "",
                alumno != null ? optSafe(alumno, "codigo", "") : "",
                alumno != null ? optSafe(alumno, "beca", "") : "",
                alumno != null ? optSafe(alumno, "menu", "") : ""
        );
    }

    @NonNull
    private static String optSafe(@NonNull JSONObject obj, @NonNull String key, @Nullable String fallback) {
        if (obj.isNull(key)) {
            return fallback != null ? fallback : "";
        }
        String value = obj.optString(key, fallback != null ? fallback : "");
        return value != null ? value : "";
    }
}
