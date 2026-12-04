package com.ejemplo.comedor.ui.secretaria.saldo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.repository.SecretariaSaldoRepository;

import java.math.BigDecimal;

/**
 * ViewModel para recargar saldo de alumnos en secretaría, incluyendo autocompletado
 * del nombre por código y validación de alumno no becado.
 */
public class SecretariaSaldoViewModel extends ViewModel {

    private static final String LOOKUP_REQUEST_TAG = "SecretariaSaldoLookup";
    private static final String RECARGA_REQUEST_TAG = "SecretariaSaldoRecarga";

    /**
     * Representa el estado visual del nombre mostrado debajo del buscador de código.
     */
    public static final class NombreDisplayState {
        public enum Mode {
            PLACEHOLDER,
            FOUND,
            NOT_FOUND
        }

        @NonNull
        private final Mode mode;
        @Nullable
        private final String nombre;

        private NombreDisplayState(@NonNull Mode mode, @Nullable String nombre) {
            this.mode = mode;
            this.nombre = nombre;
        }

        @NonNull
        public static NombreDisplayState placeholder() {
            return new NombreDisplayState(Mode.PLACEHOLDER, null);
        }

        @NonNull
        public static NombreDisplayState found(@NonNull String nombre) {
            return new NombreDisplayState(Mode.FOUND, nombre);
        }

        @NonNull
        public static NombreDisplayState notFound() {
            return new NombreDisplayState(Mode.NOT_FOUND, null);
        }

        @NonNull
        public Mode getMode() {
            return mode;
        }

        @Nullable
        public String getNombre() {
            return nombre;
        }
    }

    private final SecretariaSaldoRepository saldoRepository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<NombreDisplayState> nombreState =
            new MutableLiveData<>(NombreDisplayState.placeholder());
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> notFoundToastEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> clearFormEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public SecretariaSaldoViewModel(@NonNull SecretariaSaldoRepository saldoRepository) {
        this.saldoRepository = saldoRepository;
    }

    @NonNull
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    @NonNull
    public LiveData<NombreDisplayState> getNombreState() {
        return nombreState;
    }

    @NonNull
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getNotFoundToastEvent() {
        return notFoundToastEvent;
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
     * Consulta el nombre del alumno cuando el código alcanza los 10 caracteres.
     */
    public void onCodigoChanged(@Nullable String rawCodigo) {
        saldoRepository.cancelRequests(LOOKUP_REQUEST_TAG);
        if (rawCodigo == null || rawCodigo.length() != 10) {
            nombreState.setValue(NombreDisplayState.placeholder());
            return;
        }

        saldoRepository.getAlumnoNombre(rawCodigo, LOOKUP_REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.isSuccess()) {
                String nombre = result.getData();
                if (nombre != null) {
                    nombreState.setValue(NombreDisplayState.found(nombre));
                } else {
                    nombreState.setValue(NombreDisplayState.notFound());
                }
            } else if (result.isError()) {
                if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                    messageEvent.setValue(new Event<>(result.getMessage()));
                } else {
                    notFoundToastEvent.setValue(new Event<>(null));
                }
            }
        });
    }

    /**
     * Valida código y monto, verifica si es becado y registra la recarga de saldo.
     */
    public void recargarSaldo(@Nullable String rawCodigo, @Nullable String rawSaldo) {
        String codigoTexto = rawCodigo != null ? rawCodigo.trim() : "";
        String saldoTexto = rawSaldo != null ? rawSaldo.trim() : "";

        if (saldoTexto.isEmpty() || codigoTexto.isEmpty()) {
            messageEvent.setValue(new Event<>("Hay campos vacios!!"));
            return;
        }
        BigDecimal monto = NumberUtils.parseDecimalOrNull(saldoTexto);
        if (monto == null) {
            messageEvent.setValue(new Event<>("Ingresa un monto válido (hasta 2 decimales, ej. 10.50)"));
            return;
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            messageEvent.setValue(new Event<>("El monto debe ser mayor a 0"));
            return;
        }

        isLoading.setValue(true);
        saldoRepository.recargarSaldo(codigoTexto, monto.toPlainString(), RECARGA_REQUEST_TAG, result -> {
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
                nombreState.setValue(NombreDisplayState.placeholder());
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        saldoRepository.cancelRequests(LOOKUP_REQUEST_TAG);
        saldoRepository.cancelRequests(RECARGA_REQUEST_TAG);
    }
}
