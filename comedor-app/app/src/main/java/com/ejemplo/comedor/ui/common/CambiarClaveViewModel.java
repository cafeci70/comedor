package com.ejemplo.comedor.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.PasswordValidator;
import com.ejemplo.comedor.data.repository.AuthRepository;

/**
 * ViewModel compartido para que Alumnos, Secretarías y Validadores cambien su contraseña.
 */
public class CambiarClaveViewModel extends ViewModel {

    private static final String REQUEST_TAG = "CambiarClaveViewModel";

    private final AuthRepository authRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> clearFieldsEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public CambiarClaveViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getClearFieldsEvent() {
        return clearFieldsEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Valida las contraseñas ingresadas y envía la actualización al backend.
     */
    public void cambiarClave(@Nullable String rawActual,
                             @Nullable String rawNueva,
                             @Nullable String rawConfirmar) {
        String actual = rawActual != null ? rawActual.trim() : "";
        String nueva = rawNueva != null ? rawNueva.trim() : "";
        String confirmar = rawConfirmar != null ? rawConfirmar.trim() : "";

        String error = PasswordValidator.validatePasswordChange(actual, nueva, confirmar);
        if (error != null) {
            messageEvent.setValue(new Event<>(error));
            return;
        }

        isLoading.setValue(true);
        authRepository.cambiarClave(actual, nueva, confirmar, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                String msg = result.getData() != null && !result.getData().isEmpty()
                        ? result.getData()
                        : "Contraseña actualizada correctamente.";
                messageEvent.setValue(new Event<>(msg));
                clearFieldsEvent.setValue(new Event<>(null));
            } else if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        authRepository.cancelRequests(REQUEST_TAG);
    }
}
