package com.ejemplo.comedor.ui.alumno.menu;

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
 * ViewModel para la pantalla de consulta paginada de menú del alumno.
 */
public class AlumnoMenuViewModel extends ViewModel {

    public static final int PAGE_SIZE = 20;
    private static final String REQUEST_TAG = "AlumnoMenuViewModel";

    private final MenuRepository menuRepository;

    private final MutableLiveData<Resource<PaginatedResult<MenuHorarioItem>>> menuState = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> errorMessageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Void>> sessionExpiredEvent = new MutableLiveData<>();

    public AlumnoMenuViewModel(@NonNull MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @NonNull
    public LiveData<Resource<PaginatedResult<MenuHorarioItem>>> getMenuState() {
        return menuState;
    }

    @NonNull
    public LiveData<Event<String>> getErrorMessageEvent() {
        return errorMessageEvent;
    }

    @NonNull
    public LiveData<Event<Void>> getSessionExpiredEvent() {
        return sessionExpiredEvent;
    }

    /**
     * Solicita la primera página del menú diario/semanal desde el repositorio.
     */
    public void loadMenuHorario() {
        loadMenuHorarioPage(1);
    }

    /**
     * Solicita una página específica del menú diario/semanal desde el repositorio.
     */
    public void loadMenuHorarioPage(int page) {
        int safePage = Math.max(1, page);
        Resource<PaginatedResult<MenuHorarioItem>> current = menuState.getValue();
        PaginatedResult<MenuHorarioItem> previous = current != null ? current.getData() : null;
        menuState.setValue(Resource.loading(previous));

        menuRepository.getMenuHorarioPage(safePage, PAGE_SIZE, REQUEST_TAG, result -> {
            menuState.setValue(result);
            if (result.isUnauthorized()) {
                sessionExpiredEvent.setValue(new Event<>(null));
            } else if (result.isError() && result.getMessage() != null && !result.getMessage().isEmpty()) {
                errorMessageEvent.setValue(new Event<>(result.getMessage()));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.cancelRequests(REQUEST_TAG);
    }
}
