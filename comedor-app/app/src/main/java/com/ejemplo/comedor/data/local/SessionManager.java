package com.ejemplo.comedor.data.local;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.data.model.ValidadorSession;

/**
 * Administrador local en memoria de la sesión del usuario autenticado
 * (perfil de alumno, secretaría o validador de comedor).
 */
public class SessionManager {

    @Nullable
    private AlumnoSession alumnoSession;
    @Nullable
    private SecretariaSession secretariaSession;
    @Nullable
    private ValidadorSession validadorSession;

    /**
     * Guarda la sesión autenticada del alumno en memoria.
     */
    public void setAlumnoSession(@NonNull AlumnoSession session) {
        this.alumnoSession = session;
    }

    /**
     * Indica si existe una sesión activa válida de alumno en memoria.
     */
    public boolean hasAlumnoSession() {
        return alumnoSession != null
                && alumnoSession.getId() != null && !alumnoSession.getId().isEmpty()
                && alumnoSession.getCodigo() != null && !alumnoSession.getCodigo().isEmpty();
    }

    /**
     * Devuelve los datos de la sesión del alumno actual o null si no hay sesión activa.
     */
    @Nullable
    public AlumnoSession getAlumnoSession() {
        return hasAlumnoSession() ? alumnoSession : null;
    }

    /**
     * Actualiza el saldo en la sesión activa del alumno, si existe.
     */
    public void updateAlumnoSaldo(@Nullable String nuevoSaldo) {
        if (alumnoSession != null) {
            alumnoSession = alumnoSession.withSaldo(nuevoSaldo);
        }
    }

    /**
     * Guarda la sesión autenticada de secretaría en memoria.
     */
    public void setSecretariaSession(@NonNull SecretariaSession session) {
        this.secretariaSession = session;
    }

    /**
     * Indica si existe una sesión activa válida de secretaría en memoria.
     */
    public boolean hasSecretariaSession() {
        return secretariaSession != null
                && secretariaSession.getNombre() != null
                && !secretariaSession.getNombre().isEmpty();
    }

    /**
     * Devuelve los datos de la sesión de secretaría actual o null si no hay sesión activa.
     */
    @Nullable
    public SecretariaSession getSecretariaSession() {
        return hasSecretariaSession() ? secretariaSession : null;
    }

    /**
     * Guarda la sesión autenticada del validador de comedor en memoria.
     */
    public void setValidadorSession(@NonNull ValidadorSession session) {
        this.validadorSession = session;
    }

    /**
     * Indica si existe una sesión activa válida de validador en memoria.
     */
    public boolean hasValidadorSession() {
        return validadorSession != null
                && validadorSession.getNombre() != null
                && !validadorSession.getNombre().isEmpty();
    }

    /**
     * Devuelve los datos de la sesión del validador actual o null si no hay sesión activa.
     */
    @Nullable
    public ValidadorSession getValidadorSession() {
        return hasValidadorSession() ? validadorSession : null;
    }

    /**
     * Limpia todos los datos de sesión almacenados en memoria.
     */
    public void clearSession() {
        alumnoSession = null;
        secretariaSession = null;
        validadorSession = null;
    }
}
