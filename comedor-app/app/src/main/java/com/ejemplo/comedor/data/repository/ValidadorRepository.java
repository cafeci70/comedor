package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.EntregasResumen;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.model.ValidacionQrResult;
import com.ejemplo.comedor.data.remote.TurnosRemoteDataSource;
import com.ejemplo.comedor.data.remote.ValidadorRemoteDataSource;

/**
 * Repositorio de operaciones del Validador de Comedor (canje QR y control de entregas).
 */
public class ValidadorRepository {

    private final ValidadorRemoteDataSource remoteDataSource;
    private final TurnosRemoteDataSource turnosRemoteDataSource;

    public ValidadorRepository(@NonNull ValidadorRemoteDataSource remoteDataSource,
                               @NonNull TurnosRemoteDataSource turnosRemoteDataSource) {
        this.remoteDataSource = remoteDataSource;
        this.turnosRemoteDataSource = turnosRemoteDataSource;
    }

    /**
     * Valida y marca como usado un ticket QR o código manual de alumno para el turno indicado.
     */
    public void validarQr(@NonNull String turno,
                          @Nullable String qrPayload,
                          @Nullable String codigoManual,
                          @Nullable Object tag,
                          @NonNull ResultCallback<ValidacionQrResult> callback) {
        remoteDataSource.validarQr(turno, qrPayload, codigoManual, tag, callback);
    }

    /**
     * Consulta los contadores de tickets usados, pendientes y vencidos de hoy.
     */
    public void fetchResumenEntregas(@Nullable Object tag,
                                     @NonNull ResultCallback<EntregasResumen> callback) {
        remoteDataSource.fetchResumenEntregas(tag, callback);
    }

    /**
     * Consulta la configuración vigente de horarios y habilitación de turnos.
     */
    public void fetchTurnosConfig(@Nullable Object tag,
                                  @NonNull ResultCallback<TurnosConfig> callback) {
        turnosRemoteDataSource.fetchTurnos(tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
        turnosRemoteDataSource.cancelRequests(tag);
    }
}
