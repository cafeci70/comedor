package com.ejemplo.comedor.data.model;

import androidx.annotation.Nullable;

/**
 * Representa los datos de perfil de la sesión del validador de comedor autenticado.
 */
public final class ValidadorSession {

    @Nullable
    private final String codigo;
    @Nullable
    private final String nombre;
    @Nullable
    private final String apellido;
    @Nullable
    private final String direccion;
    @Nullable
    private final String celular;
    @Nullable
    private final String correo;

    public ValidadorSession(@Nullable String codigo,
                            @Nullable String nombre,
                            @Nullable String apellido,
                            @Nullable String direccion,
                            @Nullable String celular,
                            @Nullable String correo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.direccion = direccion;
        this.celular = celular;
        this.correo = correo;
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
    public String getApellido() {
        return apellido;
    }

    @Nullable
    public String getDireccion() {
        return direccion;
    }

    @Nullable
    public String getCelular() {
        return celular;
    }

    @Nullable
    public String getCorreo() {
        return correo;
    }
}
