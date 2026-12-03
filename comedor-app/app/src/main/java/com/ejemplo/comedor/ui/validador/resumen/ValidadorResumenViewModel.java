package com.ejemplo.comedor.ui.validador.resumen;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.EntregasResumen;
import com.ejemplo.comedor.data.repository.ValidadorRepository;

/**
 * ViewModel para el control de entregas en puerta de comedor
 * (tickets usados, pendientes y vencidos del día).
 */
public class ValidadorResumenViewModel extends ViewModel {

    private static final String REQUEST_TAG = "ValidadorResumenViewModel";

    private final ValidadorRepository validadorRepository;
    private final MutableLiveData<Resource<EntregasResumen>> resumenResource = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> unauthorizedEvent = new MutableLiveData<>();

    public ValidadorResumenViewModel(@NonNull ValidadorRepository validadorRepository) {
        this.validadorRepository = validadorRepository;
    }

    @NonNull
    public LiveData<Resource<EntregasResumen>> getResumenResource() {
        return resumenResource;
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
     * Consulta los totales de entregas del día y sincroniza en el servidor los tickets vencidos.
     */
    public void loadResumen() {
        Resource<EntregasResumen> current = resumenResource.getValue();
        EntregasResumen previous = current != null ? current.getData() : null;
        resumenResource.setValue(Resource.loading(previous));

        validadorRepository.fetchResumenEntregas(REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                resumenResource.setValue(result);
                unauthorizedEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                resumenResource.setValue(result);
            } else {
                resumenResource.setValue(Resource.error(result.getMessage(), previous));
                if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getMessage()));
                }
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        validadorRepository.cancelRequests(REQUEST_TAG);
    }
}
