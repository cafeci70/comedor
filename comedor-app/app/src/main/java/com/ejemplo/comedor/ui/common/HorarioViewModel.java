package com.ejemplo.comedor.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.repository.MenuRepository;

/**
 * ViewModel compartido para cargar los horarios vigentes configurados por el administrador.
 */
public class HorarioViewModel extends ViewModel {

    private static final String REQUEST_TAG = "HorarioViewModel";

    private final MenuRepository menuRepository;
    private final MutableLiveData<TurnosConfig> turnosConfig = new MutableLiveData<>(TurnosConfig.allEnabled());

    public HorarioViewModel(@NonNull MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @NonNull
    public LiveData<TurnosConfig> getTurnosConfig() {
        return turnosConfig;
    }

    public void loadHorarios() {
        menuRepository.getTurnosConfig(REQUEST_TAG, result -> {
            if (result.isSuccess() && result.getData() != null) {
                turnosConfig.setValue(result.getData());
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.cancelRequests(REQUEST_TAG);
    }
}
