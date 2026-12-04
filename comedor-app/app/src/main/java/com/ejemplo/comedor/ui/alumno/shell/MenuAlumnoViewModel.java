package com.ejemplo.comedor.ui.alumno.shell;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.AppExecutors;
import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.repository.AlumnoTicketRepository;
import com.ejemplo.comedor.data.repository.AuthRepository;
import com.ejemplo.comedor.data.repository.SessionRepository;

import java.math.BigDecimal;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * ViewModel para la actividad contenedora del módulo Alumno: valida la sesión,
 * expone el correo en el encabezado lateral, gestiona el cierre de sesión
 * y ejecuta el sondeo periódico de saldo recibido.
 */
public class MenuAlumnoViewModel extends ViewModel {

    private static final String POLL_SALDO_TAG = "POLL_SALDO";
    private static final long POLL_INTERVAL_MS = 5000L;

    private final SessionRepository sessionRepository;
    private final AuthRepository authRepository;
    private final AlumnoTicketRepository ticketRepository;
    private final AppExecutors appExecutors;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private final MutableLiveData<String> correoHeader = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> saldoMessageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateToLoginEvent = new MutableLiveData<>();

    private boolean isPolling = false;
    @Nullable
    private ScheduledFuture<?> pollFuture;

    public MenuAlumnoViewModel(@NonNull SessionRepository sessionRepository,
                               @NonNull AuthRepository authRepository,
                               @NonNull AlumnoTicketRepository ticketRepository,
                               @NonNull AppExecutors appExecutors) {
        this.sessionRepository = sessionRepository;
        this.authRepository = authRepository;
        this.ticketRepository = ticketRepository;
        this.appExecutors = appExecutors;
    }

    @NonNull
    public LiveData<String> getCorreoHeader() {
        return correoHeader;
    }

    @NonNull
    public LiveData<Event<String>> getSaldoMessageEvent() {
        return saldoMessageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getNavigateToLoginEvent() {
        return navigateToLoginEvent;
    }

    /**
     * Verifica la sesión activa de alumno y publica el correo del encabezado.
     */
    public void verifySession() {
        AlumnoSession session = sessionRepository.getAlumnoSession();
        if (session == null) {
            navigateToLoginEvent.setValue(new Event<>(null));
            return;
        }
        if (session.getCorreo() != null) {
            correoHeader.setValue(session.getCorreo());
        }
    }

    /**
     * Inicia el sondeo periódico de saldo cada 5 segundos si hay sesión activa.
     */
    public void startSaldoPolling() {
        if (isPolling || !sessionRepository.hasAlumnoSession()) {
            return;
        }
        isPolling = true;
        pollFuture = scheduler.scheduleWithFixedDelay(
                () -> appExecutors.mainThread().execute(this::consultarSaldoActual),
                0L,
                POLL_INTERVAL_MS,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * Detiene el sondeo periódico de saldo y cancela peticiones pendientes.
     */
    public void stopSaldoPolling() {
        isPolling = false;
        if (pollFuture != null) {
            pollFuture.cancel(false);
            pollFuture = null;
        }
        ticketRepository.cancelRequests(POLL_SALDO_TAG);
    }

    /**
     * Cierra la sesión actual de alumno y solicita navegar al login.
     */
    public void logout() {
        stopSaldoPolling();
        authRepository.logout();
        navigateToLoginEvent.setValue(new Event<>(null));
    }

    private void consultarSaldoActual() {
        if (!isPolling || !sessionRepository.hasAlumnoSession()) {
            return;
        }
        ticketRepository.pollSaldoUpdate(POLL_SALDO_TAG, result -> {
            if (result.isUnauthorized()) {
                stopSaldoPolling();
                authRepository.logout();
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            BigDecimal incremento = result.getData();
            if (result.isSuccess() && incremento != null && incremento.compareTo(BigDecimal.ZERO) > 0) {
                saldoMessageEvent.setValue(new Event<>("Saldo recibido de " + NumberUtils.formatMoney(incremento.doubleValue())));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopSaldoPolling();
        scheduler.shutdownNow();
    }
}
