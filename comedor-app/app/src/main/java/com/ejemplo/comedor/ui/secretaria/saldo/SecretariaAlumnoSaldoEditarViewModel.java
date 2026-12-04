package com.ejemplo.comedor.ui.secretaria.saldo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.repository.SecretariaSaldoRepository;

import java.math.BigDecimal;

/**
 * ViewModel para editar el saldo de un alumno seleccionado desde secretaría.
 */
public class SecretariaAlumnoSaldoEditarViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaAlumnoSaldoEditarViewModel";

    private final SecretariaSaldoRepository saldoRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateBackEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public SecretariaAlumnoSaldoEditarViewModel(@NonNull SecretariaSaldoRepository saldoRepository) {
        this.saldoRepository = saldoRepository;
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
    public LiveData<Event<Void>> getNavigateBackEvent() {
        return navigateBackEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Valida el nuevo saldo y envía la actualización al servidor.
     */
    public void updateSaldo(@Nullable String alumCodigo, @Nullable String rawSaldo) {
        String saldoTexto = rawSaldo != null ? rawSaldo.trim() : "";
        if (saldoTexto.isEmpty()) {
            messageEvent.setValue(new Event<>("Ingrese el saldo"));
            return;
        }
        BigDecimal monto = NumberUtils.parseDecimalOrNull(saldoTexto);
        if (monto == null) {
            messageEvent.setValue(new Event<>("Ingresa un saldo válido (hasta 2 decimales, ej. 12.50)"));
            return;
        }
        if (monto.compareTo(BigDecimal.ZERO) < 0) {
            messageEvent.setValue(new Event<>("El saldo no puede ser negativo"));
            return;
        }
        if (alumCodigo == null || alumCodigo.isEmpty()) {
            messageEvent.setValue(new Event<>("No se seleccionó ningún alumno"));
            return;
        }

        isLoading.setValue(true);
        saldoRepository.updateAlumnoSaldo(alumCodigo, monto.toPlainString(), REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                if (result.getData() != null && !result.getData().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getData()));
                }
                navigateBackEvent.setValue(new Event<>(null));
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        saldoRepository.cancelRequests(REQUEST_TAG);
    }
}
