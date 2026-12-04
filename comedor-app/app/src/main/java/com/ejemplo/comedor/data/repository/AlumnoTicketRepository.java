package com.ejemplo.comedor.data.repository;

import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.AppExecutors;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.local.SessionManager;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.model.TicketCompraEstado;
import com.ejemplo.comedor.data.model.TicketReporte;
import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.remote.AlumnoTicketRemoteDataSource;
import com.ejemplo.comedor.data.remote.TurnosRemoteDataSource;

import java.nio.charset.StandardCharsets;

import net.glxn.qrgen.android.QRCode;

/**
 * Repositorio para consultar y operar sobre los tickets del alumno autenticado.
 * Genera el mapa de bits del código QR en un hilo secundario mediante {@link AppExecutors}.
 */
public class AlumnoTicketRepository {

    private final AlumnoTicketRemoteDataSource remoteDataSource;
    private final TurnosRemoteDataSource turnosRemoteDataSource;
    private final SessionManager sessionManager;
    private final AppExecutors appExecutors;

    public AlumnoTicketRepository(@NonNull AlumnoTicketRemoteDataSource remoteDataSource,
                                  @NonNull TurnosRemoteDataSource turnosRemoteDataSource,
                                  @NonNull SessionManager sessionManager,
                                  @NonNull AppExecutors appExecutors) {
        this.remoteDataSource = remoteDataSource;
        this.turnosRemoteDataSource = turnosRemoteDataSource;
        this.sessionManager = sessionManager;
        this.appExecutors = appExecutors;
    }

    public boolean hasValidAlumnoSession() {
        return sessionManager.hasAlumnoSession();
    }

    @Nullable
    public AlumnoSession getAlumnoSession() {
        return sessionManager.getAlumnoSession();
    }

    /**
     * Verifica si el alumno ya compró hoy el ticket del tipo indicado.
     */
    public void checkSiCompro(@NonNull TicketTipo tipo,
                              @Nullable Object tag,
                              @NonNull ResultCallback<Boolean> callback) {
        AlumnoSession session = sessionManager.getAlumnoSession();
        if (session == null || session.getId() == null) {
            return;
        }
        remoteDataSource.checkSiCompro(tipo, session.getId(), tag, callback);
    }

    /**
     * Evalúa primero si el turno fue deshabilitado por el administrador y, si está activo,
     * comprueba menú disponible y stock según condición de beca.
     */
    public void loadCompraEstado(@NonNull TicketTipo tipo,
                                 @Nullable Object tag,
                                 @NonNull ResultCallback<TicketCompraEstado> callback) {
        turnosRemoteDataSource.fetchTurnos(tag, turnosResult -> {
            if (turnosResult.isUnauthorized()) {
                callback.onResult(Resource.unauthorized(turnosResult.getMessage()));
                return;
            }
            if (turnosResult.isSuccess() && turnosResult.getData() != null) {
                TurnosConfig.TurnoEstado estado = turnosResult.getData().getEstado(tipo);
                if (!estado.isHabilitado()) {
                    callback.onResult(Resource.success(
                            TicketCompraEstado.disabledByAdmin(estado.getMotivoOrDefault())
                    ));
                    return;
                }
            }

            remoteDataSource.checkHayMenu(tag, menuResult -> {
                if (menuResult.isUnauthorized()) {
                    callback.onResult(Resource.unauthorized(menuResult.getMessage()));
                    return;
                }
                if (!Boolean.TRUE.equals(menuResult.getData())) {
                    callback.onResult(Resource.success(TicketCompraEstado.noSale()));
                    return;
                }
                AlumnoSession session = sessionManager.getAlumnoSession();
                boolean esBecado = session != null && "si".equals(session.getBeca());
                remoteDataSource.fetchStockDisponible(tipo, esBecado, tag, stockResult -> {
                    if (stockResult.isUnauthorized()) {
                        callback.onResult(Resource.unauthorized(stockResult.getMessage()));
                        return;
                    }
                    if (stockResult.isError()) {
                        callback.onResult(Resource.error(stockResult.getMessage()));
                        return;
                    }
                    Integer stock = stockResult.getData();
                    if (stock == null) {
                        callback.onResult(Resource.success(TicketCompraEstado.noSale()));
                    } else if (stock <= 0) {
                        callback.onResult(Resource.success(TicketCompraEstado.outOfStock(stock)));
                    } else {
                        callback.onResult(Resource.success(TicketCompraEstado.ready(stock)));
                    }
                });
            });
        });
    }

    /**
     * Registra la compra, confirma en el servidor que quedó registrada y actualiza
     * el saldo en sesión si la operación fue exitosa.
     */
    public void comprarTicket(@NonNull TicketTipo tipo,
                              @Nullable Object tag,
                              @NonNull ResultCallback<Boolean> callback) {
        AlumnoSession session = sessionManager.getAlumnoSession();
        if (session == null || session.getId() == null || session.getCodigo() == null) {
            return;
        }

        remoteDataSource.registrarCompra(tipo, session.getCodigo(), tag, compraResult -> {
            if (compraResult.isUnauthorized()) {
                callback.onResult(Resource.unauthorized(compraResult.getMessage()));
                return;
            }
            if (!compraResult.isSuccess()) {
                callback.onResult(Resource.error(compraResult.getMessage()));
                return;
            }

            remoteDataSource.checkSiCompro(tipo, session.getId(), tag, checkResult -> {
                if (checkResult.isUnauthorized()) {
                    callback.onResult(Resource.unauthorized(checkResult.getMessage()));
                    return;
                }
                if (checkResult.isError()) {
                    callback.onResult(Resource.error("No se pudo verificar la compra"));
                    return;
                }
                if (Boolean.TRUE.equals(checkResult.getData())) {
                    refreshSaldoAlumno(tag);
                    callback.onResult(Resource.success(true));
                } else {
                    callback.onResult(Resource.error("No se pudo registrar la compra"));
                }
            });
        });
    }

    /**
     * Refresca el saldo del alumno desde el servidor y lo sincroniza en la sesión local.
     */
    public void refreshSaldoAlumno(@Nullable Object tag) {
        AlumnoSession session = sessionManager.getAlumnoSession();
        if (session == null || session.getId() == null) {
            return;
        }
        remoteDataSource.fetchSaldoAlumno(session.getId(), tag, result -> {
            if (result.isSuccess() && result.getData() != null) {
                sessionManager.updateAlumnoSaldo(result.getData());
            }
        });
    }

    /**
     * Consulta periódicamente el saldo del alumno, actualiza la sesión local y devuelve
     * el incremento recibido si aumentó respecto al valor previo (o null si no hubo incremento).
     */
    public void pollSaldoUpdate(@Nullable Object tag,
                                @NonNull ResultCallback<Integer> callback) {
        AlumnoSession session = sessionManager.getAlumnoSession();
        if (session == null || session.getId() == null) {
            return;
        }
        remoteDataSource.fetchSaldoAlumno(session.getId(), tag, result -> {
            if (result.isUnauthorized()) {
                sessionManager.clearSession();
                callback.onResult(Resource.unauthorized(result.getMessage()));
                return;
            }
            if (!result.isSuccess() || result.getData() == null || result.getData().trim().isEmpty()) {
                return;
            }
            try {
                int saldoNuevoInt = Integer.parseInt(result.getData().trim());
                Integer incremento = null;
                String saldoActual = session.getSaldo();
                if (saldoActual != null && !saldoActual.trim().isEmpty()) {
                    int saldoActualInt = Integer.parseInt(saldoActual.trim());
                    if (saldoNuevoInt > saldoActualInt) {
                        incremento = saldoNuevoInt - saldoActualInt;
                    }
                }
                sessionManager.updateAlumnoSaldo(String.valueOf(saldoNuevoInt));
                callback.onResult(Resource.success(incremento));
            } catch (NumberFormatException ignored) {
                // Ignora valores de saldo con formato inválido durante la consulta periódica
            }
        });
    }

    /**
     * Obtiene el ticket diario comprado y genera su código QR fuera del hilo principal.
     */
    public void getTicketReporte(@NonNull TicketTipo tipo,
                                 @Nullable Object tag,
                                 @NonNull ResultCallback<TicketReporte> callback) {
        AlumnoSession session = sessionManager.getAlumnoSession();
        if (session == null || session.getId() == null || session.getCodigo() == null) {
            return;
        }

        remoteDataSource.fetchTicketReporte(tipo, session.getId(), session.getCodigo(), tag, result -> {
            if (!result.isSuccess() || result.getData() == null) {
                callback.onResult(result);
                return;
            }
            TicketReporte rawTicket = result.getData();
            appExecutors.diskIO().execute(() -> {
                Bitmap bitmap = QRCode.from(rawTicket.getQrPayload())
                        .withCharset(StandardCharsets.UTF_8.name())
                        .withSize(500, 500)
                        .bitmap();
                TicketReporte withQr = rawTicket.withQrBitmap(bitmap);
                appExecutors.mainThread().execute(() -> callback.onResult(Resource.success(withQr)));
            });
        });
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
        turnosRemoteDataSource.cancelRequests(tag);
    }
}
