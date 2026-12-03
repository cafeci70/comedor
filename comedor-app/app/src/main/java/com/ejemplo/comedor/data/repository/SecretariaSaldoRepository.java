package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.AlumnoResumen;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.SaldoMovimiento;
import com.ejemplo.comedor.data.remote.SecretariaSaldoRemoteDataSource;

/**
 * Repositorio para consultar y actualizar saldos de alumnos desde secretaría.
 */
public class SecretariaSaldoRepository {

    private final SecretariaSaldoRemoteDataSource remoteDataSource;

    public SecretariaSaldoRepository(@NonNull SecretariaSaldoRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    /**
     * Consulta los datos y el saldo actual de un alumno a partir de su código.
     */
    public void getAlumnoByCodigo(@NonNull String codigo,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<AlumnoResumen> callback) {
        remoteDataSource.fetchAlumnoByCodigo(codigo, tag, callback);
    }

    /**
     * Consulta el nombre completo del alumno para autocompletado rápido por código.
     */
    public void getAlumnoNombre(@NonNull String codigo,
                                @Nullable Object tag,
                                @NonNull ResultCallback<String> callback) {
        remoteDataSource.fetchAlumnoNombre(codigo, tag, callback);
    }

    /**
     * Verifica primero si el alumno es becado y, si no lo es, registra la recarga de saldo.
     */
    public void recargarSaldo(@NonNull String alumCodigo,
                              @NonNull String saldo,
                              @Nullable Object tag,
                              @NonNull ResultCallback<String> callback) {
        remoteDataSource.fetchAlumnoBecado(alumCodigo, tag, becadoResult -> {
            if (becadoResult.isUnauthorized()) {
                callback.onResult(Resource.unauthorized(becadoResult.getMessage()));
                return;
            }
            if (becadoResult.isError()) {
                callback.onResult(Resource.error(becadoResult.getMessage()));
                return;
            }
            if (Boolean.TRUE.equals(becadoResult.getData())) {
                callback.onResult(Resource.error("EL ALUMNO ES BECADO"));
                return;
            }
            remoteDataSource.generarRecarga(alumCodigo, saldo, tag, callback);
        });
    }

    /**
     * Actualiza el saldo del alumno indicado.
     */
    public void updateAlumnoSaldo(@NonNull String alumCodigo,
                                  @NonNull String saldo,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        remoteDataSource.updateAlumnoSaldo(alumCodigo, saldo, tag, callback);
    }

    /**
     * Consulta los movimientos de saldo paginados de un alumno para auditoría en caja.
     */
    public void getMovimientosSaldo(@NonNull String alumCodigo,
                                    int page,
                                    int limit,
                                    @Nullable Object tag,
                                    @NonNull ResultCallback<PaginatedResult<SaldoMovimiento>> callback) {
        remoteDataSource.fetchMovimientosSaldo(alumCodigo, page, limit, tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
    }
}
