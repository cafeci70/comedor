package com.ejemplo.comedor.core.common;

import androidx.annotation.Nullable;

/**
 * Envoltorio para datos expuestos a través de LiveData que representan eventos de un solo consumo
 * (como navegación, mensajes Toast o redirecciones por sesión expirada).
 *
 * @param <T> Tipo del contenido del evento.
 */
public class Event<T> {

    private final T content;
    private boolean hasBeenHandled = false;

    public Event(T content) {
        this.content = content;
    }

    /**
     * Devuelve el contenido si aún no ha sido consumido y lo marca como procesado.
     * Si ya fue consumido previamente, devuelve {@code null}.
     */
    @Nullable
    public T getContentIfNotHandled() {
        if (hasBeenHandled) {
            return null;
        }
        hasBeenHandled = true;
        return content;
    }

    /**
     * Devuelve el contenido sin marcarlo como consumido.
     */
    public T peekContent() {
        return content;
    }

    /**
     * Indica si el evento ya fue consumido al menos una vez.
     */
    public boolean hasBeenHandled() {
        return hasBeenHandled;
    }
}
