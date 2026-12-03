package com.ejemplo.comedor.ui.secretaria.stock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.data.repository.StockRepository;

/**
 * ViewModel para la edición de un periodo de stock de becados en secretaría.
 */
public class SecretariaStockEditarViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaStockEditarViewModel";

    private final StockRepository stockRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateBackEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public SecretariaStockEditarViewModel(@NonNull StockRepository stockRepository) {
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
    public LiveData<Event<Void>> getNavigateBackEvent() {
        return navigateBackEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Valida los datos ingresados y envía la actualización del stock al servidor.
     */
    public void updateStock(@Nullable String idStock,
                            @Nullable String periodo,
                            @Nullable String becados) {
        if (idStock == null || idStock.isEmpty()) {
            messageEvent.setValue(new Event<>("No se seleccionó ningún registro"));
            return;
        }
        if (periodo == null || periodo.isEmpty() || becados == null || becados.isEmpty()) {
            messageEvent.setValue(new Event<>("Hay campos vacios!!"));
            return;
        }

        isLoading.setValue(true);
        stockRepository.updateStock(idStock, periodo, becados, REQUEST_TAG, result -> {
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
        stockRepository.cancelRequests(REQUEST_TAG);
    }
}
