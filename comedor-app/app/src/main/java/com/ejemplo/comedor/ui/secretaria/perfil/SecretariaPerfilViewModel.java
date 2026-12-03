package com.ejemplo.comedor.ui.secretaria.perfil;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.data.repository.SessionRepository;

/**
 * ViewModel para la pantalla de perfil de secretaría.
 * Expone los datos de sesión de forma reactiva sin referencias a la UI.
 */
public class SecretariaPerfilViewModel extends ViewModel {

    private final SessionRepository sessionRepository;
    private final MutableLiveData<SecretariaSession> perfilState = new MutableLiveData<>();

    public SecretariaPerfilViewModel(@NonNull SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @NonNull
    public LiveData<SecretariaSession> getPerfilState() {
        return perfilState;
    }

    /**
     * Carga o refresca los datos actuales del perfil de secretaría desde la sesión.
     */
    public void loadPerfil() {
        SecretariaSession session = sessionRepository.getSecretariaSession();
        if (session != null) {
            perfilState.setValue(session);
        }
    }
}
