package com.ejemplo.comedor.ui.validador.escaner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.model.ValidacionQrResult;
import com.ejemplo.comedor.data.repository.ValidadorRepository;

/**
 * ViewModel de la pantalla de validación y canje de tickets QR en puerta de comedor.
 */
public class ValidadorEscanerViewModel extends ViewModel {

    private static final String REQUEST_TAG = "ValidadorEscanerViewModel";

    private final ValidadorRepository validadorRepository;
    private final MutableLiveData<String> turnoSeleccionado = new MutableLiveData<>("almuerzo");
    private final MutableLiveData<TurnosConfig> turnosConfig = new MutableLiveData<>(TurnosConfig.allEnabled());
    private final MutableLiveData<Resource<ValidacionQrResult>> validacionResource = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> unauthorizedEvent = new MutableLiveData<>();

    public ValidadorEscanerViewModel(@NonNull ValidadorRepository validadorRepository) {
        this.validadorRepository = validadorRepository;
    }

    @NonNull
    public LiveData<String> getTurnoSeleccionado() {
        return turnoSeleccionado;
    }

    @NonNull
    public LiveData<TurnosConfig> getTurnosConfig() {
        return turnosConfig;
    }

    @NonNull
    public LiveData<Resource<ValidacionQrResult>> getValidacionResource() {
        return validacionResource;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getUnauthorizedEvent() {
        return unauthorizedEvent;
    }

    /**
     * Carga horarios y selecciona automáticamente el turno sugerido por el servidor.
     */
    public void initTurnos() {
        validadorRepository.fetchTurnosConfig(REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                unauthorizedEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                turnosConfig.setValue(result.getData());
            }
        });

        validadorRepository.fetchResumenEntregas(REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                unauthorizedEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                turnoSeleccionado.setValue(result.getData().getTurnoSugerido());
            }
        });
    }

    public void seleccionarTurno(@NonNull String turno) {
        turnoSeleccionado.setValue(turno);
    }

    /**
     * Devuelve el objeto de configuración de horario del turno seleccionado actualmente.
     */
    @NonNull
    public TurnosConfig.TurnoEstado getEstadoTurnoActual() {
        TurnosConfig config = turnosConfig.getValue();
        if (config == null) {
            config = TurnosConfig.allEnabled();
        }
        String turno = turnoSeleccionado.getValue();
        if ("desayuno".equals(turno)) {
            return config.getEstado(TicketTipo.DESAYUNO);
        }
        if ("cena".equals(turno)) {
            return config.getEstado(TicketTipo.CENA);
        }
        return config.getEstado(TicketTipo.ALMUERZO);
    }

    /**
     * Valida un código QR leído con la cámara.
     */
    public void validarQrEscaneado(@Nullable String rawQr) {
        String qr = rawQr != null ? rawQr.trim() : "";
        if (qr.isEmpty()) {
            messageEvent.setValue(new Event<>("El código QR está vacío."));
            return;
        }
        ejecutarValidacion(qr, null);
    }

    /**
     * Valida manualmente mediante código de alumno o token escrito.
     */
    public void validarManual(@Nullable String rawInput) {
        String value = rawInput != null ? rawInput.trim() : "";
        if (value.isEmpty()) {
            messageEvent.setValue(new Event<>("Ingresa el código del alumno o token."));
            return;
        }
        if (value.contains("|") || value.length() >= 14) {
            ejecutarValidacion(value, null);
        } else {
            ejecutarValidacion(null, value);
        }
    }

    private void ejecutarValidacion(@Nullable String qrPayload, @Nullable String codigoManual) {
        String turno = turnoSeleccionado.getValue();
        if (turno == null || turno.isEmpty()) {
            turno = "almuerzo";
        }
        validacionResource.setValue(Resource.loading());
        validadorRepository.validarQr(turno, qrPayload, codigoManual, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                unauthorizedEvent.setValue(new Event<>(null));
                return;
            }
            validacionResource.setValue(result);
            if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        validadorRepository.cancelRequests(REQUEST_TAG);
    }
}
