package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Representa el resumen de un alumno devuelto por reporte_alumno.php.
 */
public final class AlumnoResumen {

    @NonNull
    private final String codigo;
    @NonNull
    private final String nombres;
    @NonNull
    private final String saldo;
    @NonNull
    private final String beca;

    public AlumnoResumen(@NonNull String codigo,
                         @NonNull String nombres,
                         @NonNull String saldo,
                         @NonNull String beca) {
        this.codigo = codigo;
        this.nombres = nombres;
        this.saldo = saldo;
        this.beca = beca;
    }

    /**
     * Construye una instancia a partir del objeto JSON devuelto por la API.
     */
    @NonNull
    public static AlumnoResumen fromJsonObject(@NonNull JSONObject obj) throws JSONException {
        return new AlumnoResumen(
                obj.getString("alum_codigo"),
                obj.getString("alum_nombres"),
                obj.getString("alum_saldo"),
                obj.getString("alum_beca")
        );
    }

    @NonNull
    public String getCodigo() {
        return codigo;
    }

    @NonNull
    public String getNombres() {
        return nombres;
    }

    @NonNull
    public String getSaldo() {
        return saldo;
    }

    @NonNull
    public String getBeca() {
        return beca;
    }

    /**
     * Solo se permite editar el saldo manualmente cuando el alumno no es becado.
     */
    public boolean canEditSaldo() {
        return "no".equals(beca);
    }
}
