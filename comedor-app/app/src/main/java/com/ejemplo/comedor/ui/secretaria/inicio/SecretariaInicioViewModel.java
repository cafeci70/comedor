package com.ejemplo.comedor.ui.secretaria.inicio;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.utils.DateUtils;
import com.ejemplo.comedor.data.model.ResumenVentas;
import com.ejemplo.comedor.data.repository.SecretariaReportesRepository;

import java.util.Calendar;

/**
 * ViewModel encargado de consultar y exponer el resumen diario de ventas nativo
 * para la pantalla de inicio de Secretaría.
 */
public class SecretariaInicioViewModel extends ViewModel {

    private static final String REQUEST_TAG = "SecretariaInicioViewModel";

    private final SecretariaReportesRepository reportesRepository;
    private final MutableLiveData<Resource<ResumenVentas>> resumenResource = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> unauthorizedEvent = new MutableLiveData<>();

    private int selectedYear;
    private int selectedMonthZeroBased;
    private int selectedDayOfMonth;
    private String selectedDate;

    public SecretariaInicioViewModel(@NonNull SecretariaReportesRepository reportesRepository) {
        this.reportesRepository = reportesRepository;
        Calendar calendar = Calendar.getInstance();
        this.selectedYear = calendar.get(Calendar.YEAR);
        this.selectedMonthZeroBased = calendar.get(Calendar.MONTH);
        this.selectedDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        this.selectedDate = DateUtils.formatIsoDate(selectedYear, selectedMonthZeroBased, selectedDayOfMonth);
    }

    @NonNull
    public LiveData<Resource<ResumenVentas>> getResumenResource() {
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

    @NonNull
    public String getSelectedDate() {
        return selectedDate;
    }

    public int getSelectedYear() {
        return selectedYear;
    }

    public int getSelectedMonthZeroBased() {
        return selectedMonthZeroBased;
    }

    public int getSelectedDayOfMonth() {
        return selectedDayOfMonth;
    }

    /**
     * Actualiza la fecha consultada y recarga el resumen de ventas desde el servidor.
     */
    public void selectDate(int year, int monthZeroBased, int dayOfMonth) {
        this.selectedYear = year;
        this.selectedMonthZeroBased = monthZeroBased;
        this.selectedDayOfMonth = dayOfMonth;
        this.selectedDate = DateUtils.formatIsoDate(year, monthZeroBased, dayOfMonth);
        loadResumen();
    }

    /**
     * Consulta en el servidor el resumen diario de ventas para la fecha seleccionada.
     */
    public void loadResumen() {
        Resource<ResumenVentas> current = resumenResource.getValue();
        ResumenVentas previousData = current != null ? current.getData() : null;
        resumenResource.setValue(Resource.loading(previousData));

        reportesRepository.fetchResumenVentas(selectedDate, REQUEST_TAG, result -> {
            if (result.getStatus() == Resource.Status.UNAUTHORIZED) {
                resumenResource.setValue(result);
                unauthorizedEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                resumenResource.setValue(result);
            } else {
                resumenResource.setValue(Resource.error(result.getMessage(), previousData));
                String errorMsg = result.getMessage();
                if (errorMsg != null && !errorMsg.isEmpty()) {
                    messageEvent.setValue(new Event<>(errorMsg));
                }
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        reportesRepository.cancelRequests(REQUEST_TAG);
    }
}
