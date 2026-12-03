package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.ResumenVentas;
import com.ejemplo.comedor.data.remote.SecretariaReportesRemoteDataSource;

/**
 * Repositorio encargado de obtener el resumen diario de ventas de Secretaría desde la API.
 */
public class SecretariaReportesRepository {

    private final SecretariaReportesRemoteDataSource remoteDataSource;

    public SecretariaReportesRepository(@NonNull SecretariaReportesRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    /**
     * Solicita el resumen diario de ventas para la fecha indicada (o la fecha actual si es null).
     */
    public void fetchResumenVentas(@Nullable String fecha,
                                   @Nullable Object tag,
                                   @NonNull ResultCallback<ResumenVentas> callback) {
        remoteDataSource.fetchResumenVentas(fecha, tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
    }
}
