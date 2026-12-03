package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.remote.MenuRemoteDataSource;
import com.ejemplo.comedor.data.remote.TurnosRemoteDataSource;

import java.util.List;

/**
 * Repositorio para consultar y gestionar los menús del comedor y la habilitación de sus turnos.
 * Aísla a los ViewModels de los detalles de red y del origen remoto.
 */
public class MenuRepository {

    private final MenuRemoteDataSource remoteDataSource;
    private final TurnosRemoteDataSource turnosRemoteDataSource;

    public MenuRepository(@NonNull MenuRemoteDataSource remoteDataSource,
                          @NonNull TurnosRemoteDataSource turnosRemoteDataSource) {
        this.remoteDataSource = remoteDataSource;
        this.turnosRemoteDataSource = turnosRemoteDataSource;
    }

    /**
     * Consulta qué turnos (desayuno, almuerzo, cena) están habilitados por el administrador.
     */
    public void getTurnosConfig(@Nullable Object tag,
                                @NonNull ResultCallback<TurnosConfig> callback) {
        turnosRemoteDataSource.fetchTurnos(tag, callback);
    }

    /**
     * Obtiene la lista de menús disponibles desde el servidor.
     */
    public void getMenuHorario(@Nullable Object tag,
                               @NonNull ResultCallback<List<MenuHorarioItem>> callback) {
        remoteDataSource.fetchMenuHorario(tag, callback);
    }

    /**
     * Obtiene una página de menús registrados desde el servidor.
     */
    public void getMenuHorarioPage(int page,
                                   int limit,
                                   @Nullable Object tag,
                                   @NonNull ResultCallback<PaginatedResult<MenuHorarioItem>> callback) {
        remoteDataSource.fetchMenuHorarioPage(page, limit, tag, callback);
    }

    /**
     * Registra un nuevo menú diario en el servidor.
     */
    public void registerMenuHorario(@NonNull MenuHorarioItem item,
                                    @Nullable Object tag,
                                    @NonNull ResultCallback<String> callback) {
        remoteDataSource.registerMenuHorario(item, tag, callback);
    }

    /**
     * Actualiza un menú diario existente en el servidor.
     */
    public void updateMenuHorario(@NonNull MenuHorarioItem item,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        remoteDataSource.updateMenuHorario(item, tag, callback);
    }

    /**
     * Elimina un menú diario por su identificador.
     */
    public void deleteMenuHorario(@NonNull String idMenu,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        remoteDataSource.deleteMenuHorario(idMenu, tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
        turnosRemoteDataSource.cancelRequests(tag);
    }
}
