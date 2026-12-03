package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.data.local.SessionManager;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.data.model.ValidadorSession;

/**
 * Repositorio para consultar y gestionar el estado de la sesión del usuario.
 */
public class SessionRepository {

    private final SessionManager sessionManager;

    public SessionRepository(@NonNull SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Indica si hay una sesión válida de alumno.
     */
    public boolean hasAlumnoSession() {
        return sessionManager.hasAlumnoSession();
    }

    /**
     * Obtiene los datos actuales del alumno autenticado, o null si no hay sesión.
     */
    @Nullable
    public AlumnoSession getAlumnoSession() {
        return sessionManager.getAlumnoSession();
    }

    /**
     * Indica si hay una sesión válida de secretaría.
     */
    public boolean hasSecretariaSession() {
        return sessionManager.hasSecretariaSession();
    }

    /**
     * Obtiene los datos actuales de secretaría autenticada, o null si no hay sesión.
     */
    @Nullable
    public SecretariaSession getSecretariaSession() {
        return sessionManager.getSecretariaSession();
    }

    /**
     * Indica si hay una sesión válida de validador de comedor.
     */
    public boolean hasValidadorSession() {
        return sessionManager.hasValidadorSession();
    }

    /**
     * Obtiene los datos actuales del validador autenticado, o null si no hay sesión.
     */
    @Nullable
    public ValidadorSession getValidadorSession() {
        return sessionManager.getValidadorSession();
    }
}
