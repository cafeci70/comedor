package com.ejemplo.comedor.ui.validador.shell;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.data.model.ValidadorSession;
import com.ejemplo.comedor.data.repository.AuthRepository;
import com.ejemplo.comedor.data.repository.SessionRepository;

/**
 * ViewModel para la actividad contenedora del rol Validador de Comedor.
 */
public class MenuValidadorViewModel extends ViewModel {

    private final SessionRepository sessionRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<String> nombreHeader = new MutableLiveData<>();
    private final MutableLiveData<String> correoHeader = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateToLoginEvent = new MutableLiveData<>();

    public MenuValidadorViewModel(@NonNull SessionRepository sessionRepository,
                                  @NonNull AuthRepository authRepository) {
        this.sessionRepository = sessionRepository;
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<String> getNombreHeader() {
        return nombreHeader;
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
     * Verifica que exista una sesión activa de validador; si no, regresa al login.
     */
    public void verifySession() {
        ValidadorSession session = sessionRepository.getValidadorSession();
        if (session == null) {
            navigateToLoginEvent.setValue(new Event<>(null));
            return;
        }
        String nombre = session.getNombre() != null ? session.getNombre() : "Validador";
        String apellido = session.getApellido() != null ? session.getApellido() : "";
        nombreHeader.setValue((nombre + " " + apellido).trim());
        if (session.getCorreo() != null && !session.getCorreo().isEmpty()) {
            correoHeader.setValue(session.getCorreo());
        } else if (session.getCodigo() != null) {
            correoHeader.setValue("Código: " + session.getCodigo());
        }
    }

    /**
     * Cierra la sesión actual en servidor y vuelve al login.
     */
    public void logout() {
        authRepository.logout();
        navigateToLoginEvent.setValue(new Event<>(null));
    }
}
