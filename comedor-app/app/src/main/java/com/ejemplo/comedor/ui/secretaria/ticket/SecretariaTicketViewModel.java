package com.ejemplo.comedor.ui.secretaria.ticket;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.data.repository.StockRepository;

/**
 * ViewModel para el registro de stock de becados en secretaría.
 */
public class SecretariaTicketViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaTicketViewModel";

    private final StockRepository stockRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> clearFormEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public SecretariaTicketViewModel(@NonNull StockRepository stockRepository) {
        this.stockRepository = stockRepository;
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
    public LiveData<Event<Void>> getClearFormEvent() {
        return clearFormEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Valida los campos del formulario y registra el stock de becados en el servidor.
     */
    public void registerStock(@Nullable String periodo, @Nullable String becados) {
        if (periodo == null || periodo.isEmpty() || becados == null || becados.isEmpty()) {
            messageEvent.setValue(new Event<>("Hay campos vacios!!"));
            return;
        }

        isLoading.setValue(true);
        stockRepository.registerStock(periodo, becados, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                if (result.getData() != null && !result.getData().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getData()));
                }
                clearFormEvent.setValue(new Event<>(null));
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stockRepository.cancelRequests(REQUEST_TAG);
    }
}
