package com.ejemplo.comedor.ui.secretaria.shell;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.data.repository.AuthRepository;
import com.ejemplo.comedor.data.repository.SessionRepository;

/**
 * ViewModel para la actividad contenedora de secretaría (validación de sesión,
 * correo en el encabezado lateral y cierre de sesión).
 */
public class MenuSecretariaViewModel extends ViewModel {

    private final SessionRepository sessionRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<String> correoHeader = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateToLoginEvent = new MutableLiveData<>();

    public MenuSecretariaViewModel(@NonNull SessionRepository sessionRepository,
                                   @NonNull AuthRepository authRepository) {
        this.sessionRepository = sessionRepository;
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<String> getCorreoHeader() {
        return correoHeader;
    }

    @NonNull
    public LiveData<Event<Void>> getNavigateToLoginEvent() {
        return navigateToLoginEvent;
    }

    /**
     * Verifica que exista una sesión activa de secretaría; si no, solicita volver al login.
     */
    public void verifySession() {
        SecretariaSession session = sessionRepository.getSecretariaSession();
        if (session == null) {
            navigateToLoginEvent.setValue(new Event<>(null));
            return;
        }
        if (session.getCorreo() != null) {
            correoHeader.setValue(session.getCorreo());
        }
    }

    /**
     * Cierra la sesión actual de secretaría y solicita navegar al login.
     */
    public void logout() {
        authRepository.logout();
        navigateToLoginEvent.setValue(new Event<>(null));
    }
}
