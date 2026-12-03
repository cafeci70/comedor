package com.ejemplo.comedor.ui.alumno.perfil;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.repository.SessionRepository;

/**
 * ViewModel para la pantalla de perfil del alumno.
 * Expone los datos de sesión del alumno de forma reactiva sin referencias a la UI.
 */
public class AlumnoPerfilViewModel extends ViewModel {

    private final SessionRepository sessionRepository;
    private final MutableLiveData<AlumnoSession> perfilState = new MutableLiveData<>();

    public AlumnoPerfilViewModel(@NonNull SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @NonNull
    public LiveData<AlumnoSession> getPerfilState() {
        return perfilState;
    }

    /**
     * Carga o refresca los datos actuales del perfil del alumno desde la sesión.
     */
    public void loadPerfil() {
        AlumnoSession session = sessionRepository.getAlumnoSession();
        if (session != null) {
            perfilState.setValue(session);
        }
    }
}
