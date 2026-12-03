package com.ejemplo.comedor.core.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Representa el estado de una operación asíncrona (carga, éxito, error o sesión expirada)
 * junto con los datos resultantes y un mensaje opcional para la interfaz de usuario.
 *
 * @param <T> Tipo del dato contenido en el recurso.
 */
public final class Resource<T> {

    /**
     * Estados posibles de una operación observada desde la UI.
     */
    public enum Status {
        LOADING,
        SUCCESS,
        ERROR,
        UNAUTHORIZED
    }

    @NonNull
    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final String message;

    private Resource(@NonNull Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    /**
     * Crea un recurso en estado de carga sin datos previos.
     */
    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null);
    }

    /**
     * Crea un recurso en estado de carga conservando datos previos en pantalla.
     */
    public static <T> Resource<T> loading(@Nullable T data) {
        return new Resource<>(Status.LOADING, data, null);
    }

    /**
     * Crea un recurso exitoso con el dato obtenido.
     */
    public static <T> Resource<T> success(@Nullable T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    /**
     * Crea un recurso de error con un mensaje descriptivo.
     */
    public static <T> Resource<T> error(@Nullable String message) {
        return new Resource<>(Status.ERROR, null, message);
    }

    /**
     * Crea un recurso de error conservando datos previos si existieran.
     */
    public static <T> Resource<T> error(@Nullable String message, @Nullable T data) {
        return new Resource<>(Status.ERROR, data, message);
    }

    /**
     * Crea un recurso indicando que la sesión expiró o no está autorizada (HTTP 401).
     */
    public static <T> Resource<T> unauthorized(@Nullable String message) {
        return new Resource<>(Status.UNAUTHORIZED, null, message);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getMessage() {
        return message;
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }

    public boolean isUnauthorized() {
        return status == Status.UNAUTHORIZED;
    }
}
