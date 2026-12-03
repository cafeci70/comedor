package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.StockItem;
import com.ejemplo.comedor.data.remote.StockRemoteDataSource;

import java.util.List;

/**
 * Repositorio para gestionar el stock de tickets de becados.
 */
public class StockRepository {

    private final StockRemoteDataSource remoteDataSource;

    public StockRepository(@NonNull StockRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    /**
     * Obtiene el listado completo de periodos de stock registrados.
     */
    public void getStockList(@Nullable Object tag,
                             @NonNull ResultCallback<List<StockItem>> callback) {
        remoteDataSource.fetchStockList(tag, callback);
    }

    /**
     * Obtiene una página de periodos de stock de becados.
     */
    public void getStockListPage(int page,
                                 int limit,
                                 @Nullable Object tag,
                                 @NonNull ResultCallback<PaginatedResult<StockItem>> callback) {
        remoteDataSource.fetchStockListPage(page, limit, tag, callback);
    }

    /**
     * Registra un nuevo stock de becados para el periodo indicado.
     */
    public void registerStock(@NonNull String periodo,
                              @NonNull String becados,
                              @Nullable Object tag,
                              @NonNull ResultCallback<String> callback) {
        remoteDataSource.registerStock(periodo, becados, tag, callback);
    }

    /**
     * Actualiza los datos de un registro de stock existente.
     */
    public void updateStock(@NonNull String idStock,
                            @NonNull String periodo,
                            @NonNull String becados,
                            @Nullable Object tag,
                            @NonNull ResultCallback<String> callback) {
        remoteDataSource.updateStock(idStock, periodo, becados, tag, callback);
    }

    /**
     * Elimina un registro de stock por su identificador.
     */
    public void deleteStock(@NonNull String idStock,
                            @Nullable Object tag,
                            @NonNull ResultCallback<String> callback) {
        remoteDataSource.deleteStock(idStock, tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
    }
}
