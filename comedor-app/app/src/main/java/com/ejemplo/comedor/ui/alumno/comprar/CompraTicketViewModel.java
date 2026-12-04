package com.ejemplo.comedor.ui.alumno.comprar;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.model.TicketCompraEstado;
import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.data.repository.AlumnoTicketRepository;

import java.math.BigDecimal;

/**
 * ViewModel compartido para las pantallas de compra diaria de ticket (almuerzo y cena).
 */
public class CompraTicketViewModel extends ViewModel {

    private static final String REQUEST_TAG = "CompraTicketViewModel";

    private final AlumnoTicketRepository ticketRepository;

    private final MutableLiveData<TicketCompraEstado> uiState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateToReportEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    private int stockDisponible = 0;
    private double precioTurno = 0.0;

    public CompraTicketViewModel(@NonNull AlumnoTicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @NonNull
    public LiveData<TicketCompraEstado> getUiState() {
        return uiState;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getNavigateToReportEvent() {
        return navigateToReportEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Inicializa el estado de compra comprobando sesión, si ya compró hoy y disponibilidad de stock.
     */
    public void init(@NonNull TicketTipo tipo) {
        if (!ticketRepository.hasValidAlumnoSession()) {
            stockDisponible = 0;
            uiState.setValue(TicketCompraEstado.invalidSession());
            return;
        }

        uiState.setValue(TicketCompraEstado.loading(stockDisponible));

        ticketRepository.checkSiCompro(tipo, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                // En verificación inicial, errores no 401 no bloquean el flujo principal.
                return;
            }
            if (Boolean.TRUE.equals(result.getData())) {
                navigateToReportEvent.setValue(new Event<>(null));
            }
        });

        cargarStock(tipo);
    }

    /**
     * Valida stock y saldo/beca y ejecuta la compra del ticket diario.
     */
    public void comprar(@NonNull TicketTipo tipo) {
        AlumnoSession session = ticketRepository.getAlumnoSession();
        if (session == null) {
            return;
        }
        if (stockDisponible <= 0) {
            messageEvent.setValue(new Event<>("NO HAY STOCK DISPONIBLE"));
            return;
        }

        boolean esBecado = "si".equals(session.getBeca());
        BigDecimal saldoActual = NumberUtils.parseDecimalOrNull(session.getSaldo());
        if (saldoActual == null) {
            saldoActual = BigDecimal.ZERO;
        }
        if (!esBecado) {
            if (saldoActual.compareTo(BigDecimal.ZERO) <= 0) {
                messageEvent.setValue(new Event<>("No tiene saldo disponible."));
                return;
            }
            if (precioTurno > 0 && saldoActual.compareTo(BigDecimal.valueOf(precioTurno)) < 0) {
                messageEvent.setValue(new Event<>(
                        "Saldo insuficiente (requiere " + NumberUtils.formatMoney(precioTurno) + ")"
                ));
                return;
            }
        }

        uiState.setValue(TicketCompraEstado.loading(stockDisponible));
        ticketRepository.comprarTicket(tipo, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (Boolean.TRUE.equals(result.getData())) {
                messageEvent.setValue(new Event<>("OPERACION EXITOSA"));
                navigateToReportEvent.setValue(new Event<>(null));
                return;
            }
            if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
            cargarStock(tipo);
        });
    }

    private void cargarStock(@NonNull TicketTipo tipo) {
        ticketRepository.loadCompraEstado(tipo, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isError()) {
                if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getMessage()));
                }
                return;
            }
            TicketCompraEstado estado = result.getData();
            if (estado == null) {
                stockDisponible = 0;
                uiState.setValue(TicketCompraEstado.noSale());
                return;
            }
            stockDisponible = estado.getStockDisponible();
            precioTurno = estado.getPrecioTurno();
            uiState.setValue(estado);
            if (estado.getButtonMode() == TicketCompraEstado.ButtonMode.DISABLED_BY_ADMIN
                    && estado.getDisabledMessage() != null
                    && !estado.getDisabledMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(estado.getDisabledMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        ticketRepository.cancelRequests(REQUEST_TAG);
    }
}
