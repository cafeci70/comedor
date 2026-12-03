package com.ejemplo.comedor.ui.alumno.reporte;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.TicketReporte;
import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.data.repository.AlumnoTicketRepository;

/**
 * ViewModel compartido para los reportes de ticket diario (almuerzo y cena) con QR.
 */
public class ReporteTicketViewModel extends ViewModel {

    private static final String REQUEST_TAG = "ReporteTicketViewModel";

    private final AlumnoTicketRepository ticketRepository;

    private final MutableLiveData<Resource<TicketReporte>> ticketState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public ReporteTicketViewModel(@NonNull AlumnoTicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @NonNull
    public LiveData<Resource<TicketReporte>> getTicketState() {
        return ticketState;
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
     * Carga el ticket del tipo indicado y genera su código QR.
     */
    public void loadTicket(@NonNull TicketTipo tipo) {
        ticketState.setValue(Resource.loading());
        ticketRepository.getTicketReporte(tipo, REQUEST_TAG, result -> {
            ticketState.setValue(result);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        ticketRepository.cancelRequests(REQUEST_TAG);
    }
}
