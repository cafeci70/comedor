package com.ejemplo.comedor.ui.secretaria.stock;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.StockItem;
import com.ejemplo.comedor.data.repository.StockRepository;

/**
 * ViewModel para el listado paginado y eliminación de periodos de stock en secretaría.
 */
public class SecretariaReporteStockViewModel extends ViewModel {

    public static final int PAGE_SIZE = 20;
    private static final String REQUEST_TAG = "SecretariaReporteStockViewModel";

    private final StockRepository stockRepository;

    private final MutableLiveData<Resource<PaginatedResult<StockItem>>> stockState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();
    private int currentPage = 1;

    public SecretariaReporteStockViewModel(@NonNull StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @NonNull
    public LiveData<Resource<PaginatedResult<StockItem>>> getStockState() {
        return stockState;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Solicita la primera página de periodos de stock al repositorio.
     */
    public void loadStockList() {
        loadStockListPage(1);
    }

    /**
     * Solicita una página específica de periodos de stock al repositorio.
     */
    public void loadStockListPage(int page) {
        currentPage = Math.max(1, page);
        Resource<PaginatedResult<StockItem>> current = stockState.getValue();
        PaginatedResult<StockItem> previous = current != null ? current.getData() : null;
        stockState.setValue(Resource.loading(previous));

        stockRepository.getStockListPage(currentPage, PAGE_SIZE, REQUEST_TAG, result -> {
            stockState.setValue(result);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
            } else if (result.isSuccess() && result.getData() != null) {
                currentPage = result.getData().getPage();
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    /**
     * Elimina un periodo de stock y recarga la página actual si la operación fue exitosa.
     */
    public void deleteStock(@NonNull String idStock) {
        stockRepository.deleteStock(idStock, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            } else if (result.getData() != null && !result.getData().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getData()));
            }
            if (result.isSuccess()) {
                loadStockListPage(currentPage);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stockRepository.cancelRequests(REQUEST_TAG);
    }
}
