package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;

import com.ejemplo.comedor.core.utils.NumberUtils;

import org.json.JSONObject;

import java.util.Locale;

/**
 * Representa un movimiento auditable del saldo de un alumno (recarga, ajuste o consumo).
 */
public final class SaldoMovimiento {

    private final int movId;
    @NonNull
    private final String tipo;
    private final double monto;
    private final double saldoAnterior;
    private final double saldoNuevo;
    @NonNull
    private final String observacion;
    @NonNull
    private final String fecha;
    @NonNull
    private final String responsableNombre;
    @NonNull
    private final String responsableRol;
    @NonNull
    private final String responsableCodigo;

    public SaldoMovimiento(int movId,
                           @NonNull String tipo,
                           double monto,
                           double saldoAnterior,
                           double saldoNuevo,
                           @NonNull String observacion,
                           @NonNull String fecha,
                           @NonNull String responsableNombre,
                           @NonNull String responsableRol,
                           @NonNull String responsableCodigo) {
        this.movId = movId;
        this.tipo = tipo;
        this.monto = monto;
        this.saldoAnterior = saldoAnterior;
        this.saldoNuevo = saldoNuevo;
        this.observacion = observacion;
        this.fecha = fecha;
        this.responsableNombre = responsableNombre;
        this.responsableRol = responsableRol;
        this.responsableCodigo = responsableCodigo;
    }

    public int getMovId() {
        return movId;
    }

    @NonNull
    public String getTipo() {
        return tipo;
    }

    public double getMonto() {
        return monto;
    }

    public double getSaldoAnterior() {
        return saldoAnterior;
    }

    public double getSaldoNuevo() {
        return saldoNuevo;
    }

    @NonNull
    public String getObservacion() {
        return observacion;
    }

    @NonNull
    public String getFecha() {
        return fecha;
    }

    @NonNull
    public String getResponsableNombre() {
        return responsableNombre;
    }

    @NonNull
    public String getResponsableRol() {
        return responsableRol;
    }

    @NonNull
    public String getResponsableCodigo() {
        return responsableCodigo;
    }

    /**
     * Devuelve una descripción amigable del tipo de movimiento para mostrar en la app.
     */
    @NonNull
    public String getTipoLegible() {
        switch (tipo) {
            case "recarga":
                return "Recarga en caja";
            case "ajuste_manual":
                return "Ajuste manual";
            case "compra_desayuno":
                return "Compra desayuno";
            case "compra_almuerzo":
                return "Compra almuerzo";
            case "compra_cena":
                return "Compra cena";
            default:
                return tipo;
        }
    }

    /**
     * Formatea el monto con signo explícito (+/- S/ X.XX).
     */
    @NonNull
    public String getMontoFormateado() {
        String sign = monto >= 0 ? "+" : "-";
        return sign + NumberUtils.formatMoney(Math.abs(monto));
    }

    /**
     * Formatea la variación de saldo y quién registró la operación.
     */
    @NonNull
    public String getResumenLinea() {
        return String.format(
                Locale.getDefault(),
                "%s · %s (%s)\n%s | %s → %s · %s",
                fecha,
                getTipoLegible(),
                getMontoFormateado(),
                responsableNombre,
                NumberUtils.formatMoney(saldoAnterior),
                NumberUtils.formatMoney(saldoNuevo),
                observacion.isEmpty() ? responsableRol : observacion
        );
    }

    @NonNull
    public static SaldoMovimiento fromJson(@NonNull JSONObject obj) {
        return new SaldoMovimiento(
                obj.optInt("mov_id", 0),
                obj.optString("mov_tipo", ""),
                NumberUtils.parseDoubleOrDefault(obj.optString("mov_monto", "0"), 0.0),
                NumberUtils.parseDoubleOrDefault(obj.optString("mov_saldo_anterior", "0"), 0.0),
                NumberUtils.parseDoubleOrDefault(obj.optString("mov_saldo_nuevo", "0"), 0.0),
                obj.optString("mov_observacion", "").trim(),
                obj.optString("mov_fecha", "").trim(),
                obj.optString("responsable_nombre", "Sistema").trim(),
                obj.optString("responsable_rol", "").trim(),
                obj.optString("responsable_codigo", "").trim()
        );
    }
}
