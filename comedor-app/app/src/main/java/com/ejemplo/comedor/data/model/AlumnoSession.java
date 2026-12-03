package com.ejemplo.comedor.data.model;

import androidx.annotation.Nullable;

/**
 * Representa los datos de perfil de la sesión del alumno autenticado.
 */
public final class AlumnoSession {

    @Nullable
    private final String id;
    @Nullable
    private final String codigo;
    @Nullable
    private final String nombre;
    @Nullable
    private final String apellidoPaterno;
    @Nullable
    private final String apellidoMaterno;
    @Nullable
    private final String correo;
    @Nullable
    private final String celular;
    @Nullable
    private final String saldo;
    @Nullable
    private final String beca;

    public AlumnoSession(@Nullable String id,
                         @Nullable String codigo,
                         @Nullable String nombre,
                         @Nullable String apellidoPaterno,
                         @Nullable String apellidoMaterno,
                         @Nullable String correo,
                         @Nullable String celular,
                         @Nullable String saldo,
                         @Nullable String beca) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.correo = correo;
        this.celular = celular;
        this.saldo = saldo;
        this.beca = beca;
    }

    @Nullable
    public String getId() {
        return id;
    }

    @Nullable
    public String getCodigo() {
        return codigo;
    }

    @Nullable
    public String getNombre() {
        return nombre;
    }

    @Nullable
    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    @Nullable
    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    @Nullable
    public String getCorreo() {
        return correo;
    }

    @Nullable
    public String getCelular() {
        return celular;
    }

    @Nullable
    public String getSaldo() {
        return saldo;
    }

    @Nullable
    public String getBeca() {
        return beca;
    }

    /**
     * Devuelve una copia de la sesión actualizando únicamente el saldo del alumno.
     */
    public AlumnoSession withSaldo(@Nullable String nuevoSaldo) {
        return new AlumnoSession(
                id,
                codigo,
                nombre,
                apellidoPaterno,
                apellidoMaterno,
                correo,
                celular,
                nuevoSaldo,
                beca
        );
    }
}
