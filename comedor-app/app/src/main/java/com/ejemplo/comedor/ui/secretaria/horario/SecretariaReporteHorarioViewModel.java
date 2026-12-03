package com.ejemplo.comedor.ui.secretaria.horario;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ejemplo.comedor.core.common.Event;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.repository.MenuRepository;

/**
 * ViewModel para la consulta paginada y eliminación de menús diarios en secretaría.
 */
public class SecretariaReporteHorarioViewModel extends ViewModel {

    public static final int PAGE_SIZE = 20;
    private static final String REQUEST_TAG = "SecretariaReporteHorarioViewModel";

    private final MenuRepository menuRepository;

    private final MutableLiveData<Resource<PaginatedResult<MenuHorarioItem>>> menuState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();
    private int currentPage = 1;

    public SecretariaReporteHorarioViewModel(@NonNull MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @NonNull
    public LiveData<Resource<PaginatedResult<MenuHorarioItem>>> getMenuState() {
        return menuState;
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
     * Solicita la primera página de menús registrados al repositorio.
     */
    public void loadMenuHorario() {
        loadMenuHorarioPage(1);
    }

    /**
     * Solicita una página específica de menús registrados al repositorio.
     */
    public void loadMenuHorarioPage(int page) {
        currentPage = Math.max(1, page);
        Resource<PaginatedResult<MenuHorarioItem>> current = menuState.getValue();
        PaginatedResult<MenuHorarioItem> previous = current != null ? current.getData() : null;
        menuState.setValue(Resource.loading(previous));

        menuRepository.getMenuHorarioPage(currentPage, PAGE_SIZE, REQUEST_TAG, result -> {
            menuState.setValue(result);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
            } else if (result.isSuccess() && result.getData() != null) {
                currentPage = result.getData().getPage();
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    /**
     * Elimina el menú indicado y recarga la página actual si la operación fue exitosa.
     */
    public void deleteMenu(@NonNull String idMenu) {
        menuRepository.deleteMenuHorario(idMenu, REQUEST_TAG, result -> {
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
                return;
            }
            if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getMessage()));
            } else if (result.getData() != null && !result.getData().isEmpty()) {
                messageEvent.setValue(new Event<>(result.getData()));
            }
            if (result.isSuccess()) {
                loadMenuHorarioPage(currentPage);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.cancelRequests(REQUEST_TAG);
    }
}
