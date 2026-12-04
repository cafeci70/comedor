package com.ejemplo.comedor.ui.login;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.PasswordValidator;
import com.ejemplo.comedor.data.repository.AuthRepository;

/**
 * ViewModel para restablecer una contraseña olvidada mediante código temporal (OTP) emitido en el panel web.
 */
public class RecuperarClaveViewModel extends ViewModel {

    private static final String REQUEST_TAG = "RecuperarClaveViewModel";

    private final AuthRepository authRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> recoverySuccessEvent = new MutableLiveData<>();

    public RecuperarClaveViewModel(@NonNull AuthRepository authRepository) {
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
    public LiveData<Event<String>> getRecoverySuccessEvent() {
        return recoverySuccessEvent;
    }

    /**
     * Valida código universitario/DNI, código OTP de 6 dígitos y nueva clave antes de enviar al servidor.
     */
    public void restablecerClave(@Nullable String rawCodigo,
                                 @Nullable String rawOtp,
                                 @Nullable String rawNueva,
                                 @Nullable String rawConfirmar) {
        String codigo = rawCodigo != null ? rawCodigo.trim() : "";
        String otp = rawOtp != null ? rawOtp.trim() : "";
        String nueva = rawNueva != null ? rawNueva.trim() : "";
        String confirmar = rawConfirmar != null ? rawConfirmar.trim() : "";

        String error = PasswordValidator.validateRecovery(codigo, otp, nueva, confirmar);
        if (error != null) {
            messageEvent.setValue(new Event<>(error));
            return;
        }

        isLoading.setValue(true);
        authRepository.confirmarRecuperacion(codigo, otp, nueva, confirmar, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isSuccess()) {
                String msg = result.getData() != null && !result.getData().isEmpty()
                        ? result.getData()
                        : "Contraseña restablecida correctamente.";
                messageEvent.setValue(new Event<>(msg));
                recoverySuccessEvent.setValue(new Event<>(codigo));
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
