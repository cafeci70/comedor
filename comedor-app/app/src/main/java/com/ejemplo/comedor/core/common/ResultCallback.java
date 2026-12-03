package com.ejemplo.comedor.core.common;

import androidx.annotation.NonNull;

/**
 * Callback genérico para devolver el resultado envuelto en {@link Resource}
 * desde los orígenes de datos o repositorios hacia la capa de presentación.
 *
 * @param <T> Tipo del dato devuelto en la operación.
 */
public interface ResultCallback<T> {

    /**
     * Se invoca al finalizar la operación con su estado y datos resultantes.
     */
    void onResult(@NonNull Resource<T> result);
}
