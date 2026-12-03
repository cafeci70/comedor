package com.ejemplo.comedor.ui.login;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.data.repository.AuthRepository;

/**
 * ViewModel de la pantalla de inicio de sesión.
 */
public class LoginViewModel extends ViewModel {

    private static final String REQUEST_TAG = "LoginViewModel";

    private final AuthRepository authRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<AuthRepository.LoginRole>> loginSuccessEvent = new MutableLiveData<>();

    public LoginViewModel(@NonNull AuthRepository authRepository) {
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
    public LiveData<Event<AuthRepository.LoginRole>> getLoginSuccessEvent() {
        return loginSuccessEvent;
    }

    /**
     * Valida las credenciales e inicia sesión según el rol del código ingresado.
     */
    public void login(@Nullable String rawCodigo, @Nullable String rawClave) {
        String codigo = rawCodigo != null ? rawCodigo.trim() : "";
        String clave = rawClave != null ? rawClave.trim() : "";

        if (codigo.isEmpty() || clave.isEmpty()) {
            messageEvent.setValue(new Event<>("Ingrese código y clave"));
            return;
        }

        isLoading.setValue(true);
        authRepository.login(codigo, clave, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isSuccess() && result.getData() != null) {
                loginSuccessEvent.setValue(new Event<>(result.getData()));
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
