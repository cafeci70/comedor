package com.ejemplo.comedor.ui.secretaria.horario;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.DateUtils;
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.repository.MenuRepository;

/**
 * ViewModel para la edición de un menú diario existente en secretaría.
 */
public class SecretariaHorarioEditarViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaHorarioEditarViewModel";

    private final MenuRepository menuRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<TurnosConfig> turnosConfig = new MutableLiveData<>(TurnosConfig.allEnabled());
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> navigateBackEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    @Nullable
    private String selectedDate;

    public SecretariaHorarioEditarViewModel(@NonNull MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @NonNull
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    @NonNull
    public LiveData<TurnosConfig> getTurnosConfig() {
        return turnosConfig;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getNavigateBackEvent() {
        return navigateBackEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Consulta qué turnos están habilitados por el administrador para adaptar la edición.
     */
    public void loadTurnosConfig() {
        menuRepository.getTurnosConfig(REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                turnosConfig.setValue(result.getData());
            }
        });
    }

    /**
     * Inicializa la fecha original del menú si aún no se ha seleccionado otra en esta sesión del ViewModel.
     */
    public void setInitialDate(@Nullable String fecha) {
        if (this.selectedDate == null) {
            this.selectedDate = fecha;
        }
    }

    /**
     * Actualiza la fecha seleccionada desde el CalendarView en formato YYYY-MM-DD.
     */
    public void onDateSelected(int year, int monthZeroBased, int dayOfMonth) {
        this.selectedDate = DateUtils.formatIsoDate(year, monthZeroBased, dayOfMonth);
    }

    /**
     * Valida los datos de los turnos habilitados y envía la actualización del menú al servidor.
     */
    public void updateMenu(@Nullable String idMenu,
                           @Nullable String desayuno,
                           @Nullable String almEntrada,
                           @Nullable String almPostre,
                           @Nullable String almuerzo,
                           @Nullable String almBebida,
                           @Nullable String cenEntrada,
                           @Nullable String cenPostre,
                           @Nullable String cena,
                           @Nullable String cenBebida) {
        if (idMenu == null || idMenu.isEmpty()) {
            messageEvent.setValue(new Event<>("No se seleccionó ningún menú"));
            return;
        }
        TurnosConfig config = turnosConfig.getValue();
        if (config == null) {
            config = TurnosConfig.allEnabled();
        }
        if (MenuTurnosUiHelper.hasMissingFields(
                config, desayuno, almEntrada, almPostre, almuerzo, almBebida,
                cenEntrada, cenPostre, cena, cenBebida)) {
            messageEvent.setValue(new Event<>("Completa los campos de los turnos habilitados"));
            return;
        }

        MenuHorarioItem item = MenuTurnosUiHelper.buildItem(
                idMenu,
                selectedDate != null ? selectedDate : "",
                config,
                desayuno,
                almEntrada,
                almPostre,
                almuerzo,
                almBebida,
                cenEntrada,
                cenPostre,
                cena,
                cenBebida
        );

        isLoading.setValue(true);
        menuRepository.updateMenuHorario(item, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                if (result.getData() != null && !result.getData().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getData()));
                }
                navigateBackEvent.setValue(new Event<>(null));
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.cancelRequests(REQUEST_TAG);
    }
}
