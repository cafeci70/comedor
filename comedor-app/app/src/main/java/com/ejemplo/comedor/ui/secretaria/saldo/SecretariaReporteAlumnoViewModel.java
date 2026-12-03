package com.ejemplo.comedor.ui.secretaria.saldo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.AlumnoResumen;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.SaldoMovimiento;
import com.ejemplo.comedor.data.repository.SecretariaSaldoRepository;

/**
 * ViewModel para la búsqueda de un alumno por código, visualización de saldo
 * y auditoría paginada de movimientos en caja.
 */
public class SecretariaReporteAlumnoViewModel extends ViewModel {

    public static final int MOVIMIENTOS_PAGE_SIZE = 5;
    private static final String REQUEST_TAG = "SecretariaReporteAlumnoViewModel";

    private final SecretariaSaldoRepository saldoRepository;

    private final MutableLiveData<Resource<AlumnoResumen>> alumnoState = new MutableLiveData<>();
    private final MutableLiveData<Resource<PaginatedResult<SaldoMovimiento>>> movimientosState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> clearSearchEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();
    @NonNull
    private String ultimoCodigoConsultado = "";

    public SecretariaReporteAlumnoViewModel(@NonNull SecretariaSaldoRepository saldoRepository) {
        this.saldoRepository = saldoRepository;
    }

    @NonNull
    public LiveData<Resource<AlumnoResumen>> getAlumnoState() {
        return alumnoState;
    }

    @NonNull
    public LiveData<Resource<PaginatedResult<SaldoMovimiento>>> getMovimientosState() {
        return movimientosState;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getClearSearchEvent() {
        return clearSearchEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Valida el código ingresado y consulta los datos del alumno y sus movimientos de saldo.
     */
    public void buscarAlumno(@Nullable String rawCodigo) {
        String codigo = rawCodigo != null ? rawCodigo.trim() : "";
        if (codigo.isEmpty()) {
            messageEvent.setValue(new Event<>("Ingrese el código del alumno"));
            return;
        }

        Resource<AlumnoResumen> current = alumnoState.getValue();
        AlumnoResumen previous = current != null ? current.getData() : null;
        alumnoState.setValue(Resource.loading(previous));

        saldoRepository.getAlumnoByCodigo(codigo, REQUEST_TAG, result -> {
            alumnoState.setValue(result);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess() && result.getData() != null) {
                ultimoCodigoConsultado = result.getData().getCodigo();
                clearSearchEvent.setValue(new Event<>(null));
                loadMovimientosPage(1);
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    /**
     * Carga una página del historial de movimientos de saldo del último alumno consultado.
     */
    public void loadMovimientosPage(int page) {
        if (ultimoCodigoConsultado.isEmpty()) {
            return;
        }
        int safePage = Math.max(1, page);
        Resource<PaginatedResult<SaldoMovimiento>> current = movimientosState.getValue();
        PaginatedResult<SaldoMovimiento> previous = current != null ? current.getData() : null;
        movimientosState.setValue(Resource.loading(previous));

        saldoRepository.getMovimientosSaldo(
                ultimoCodigoConsultado,
                safePage,
                MOVIMIENTOS_PAGE_SIZE,
                REQUEST_TAG,
                result -> {
                    movimientosState.setValue(result);
                    if (result.isUnauthorized()) {
                        sessionExpiredEvent.setValue(new Event<>(null));
                    } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                        messageEvent.setValue(new Event<>(result.getMessage()));
                    }
                }
        );
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        saldoRepository.cancelRequests(REQUEST_TAG);
    }
}
