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

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * ViewModel para el registro de un nuevo menú diario en secretaría.
 */
public class SecretariaHorarioViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaHorarioViewModel";

    private final MenuRepository menuRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<TurnosConfig> turnosConfig = new MutableLiveData<>(TurnosConfig.allEnabled());
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> clearFormEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    private String selectedDate;

    public SecretariaHorarioViewModel(@NonNull MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
        Calendar calendar = new GregorianCalendar();
        this.selectedDate = DateUtils.formatIsoDate(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DATE)
        );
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
    public LiveData<Event<Void>> getClearFormEvent() {
        return clearFormEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Consulta qué turnos están habilitados por el administrador para adaptar el formulario.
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
     * Actualiza la fecha seleccionada desde el CalendarView en formato YYYY-MM-DD.
     */
    public void onDateSelected(int year, int monthZeroBased, int dayOfMonth) {
        selectedDate = DateUtils.formatIsoDate(year, monthZeroBased, dayOfMonth);
    }

    /**
     * Valida los campos de los turnos habilitados y registra el menú para la fecha seleccionada.
     */
    public void registerMenu(@Nullable String desayuno,
                             @Nullable String almEntrada,
                             @Nullable String almPostre,
                             @Nullable String almuerzo,
                             @Nullable String almBebida,
                             @Nullable String cenEntrada,
                             @Nullable String cenPostre,
                             @Nullable String cena,
                             @Nullable String cenBebida) {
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
                "",
                selectedDate,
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
        menuRepository.registerMenuHorario(item, REQUEST_TAG, result -> {
            isLoading.setValue(false);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                if (result.getData() != null && !result.getData().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getData()));
                }
                clearFormEvent.setValue(new Event<>(null));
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
