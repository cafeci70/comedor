package com.ejemplo.comedor.data.remote;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8JsonArrayRequest;
import com.ejemplo.comedor.core.network.Utf8StringRequest;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.PaginatedResult;

import org.json.JSONException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Origen de datos remoto encargado de consultar y gestionar el menú diario/semanal desde la API REST.
 */
public class MenuRemoteDataSource {

    private static final String ENDPOINT_REPORTE_HORARIO = "/comedor-api/secretaria/reportes/reporte_horario.php";
    private static final String ENDPOINT_REGISTRAR_HORARIO = "/comedor-api/secretaria/registros/horario.php";
    private static final String ENDPOINT_EDITAR_MENU = "/comedor-api/secretaria/acciones/accion_menu_editar.php";
    private static final String ENDPOINT_ELIMINAR_MENU = "/comedor-api/secretaria/acciones/accion_menu_eliminar.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public MenuRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Consulta la lista de menús registrados en el servidor y notifica el resultado.
     */
    public void fetchMenuHorario(@Nullable Object tag,
                                 @NonNull ResultCallback<List<MenuHorarioItem>> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REPORTE_HORARIO);
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    try {
                        List<MenuHorarioItem> items = MenuHorarioItem.fromJsonArray(response);
                        callback.onResult(Resource.success(items));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error(e.getMessage()));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(error, "ERROR EN LA BUSQUEDA");
                    callback.onResult(Resource.error(message));
                }
        );

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Registra un nuevo menú diario para la fecha indicada en el servidor.
     */
    public void registerMenuHorario(@NonNull MenuHorarioItem item,
                                    @Nullable Object tag,
                                    @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REGISTRAR_HORARIO);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    String msg = ApiResponseParser.extractMessage(response, "OPERACION EXITOSA");
                    if (ApiResponseParser.isSuccessResponse(response)) {
                        callback.onResult(Resource.success(msg));
                    } else {
                        callback.onResult(Resource.error(msg));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo registrar el menú");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("fecha", item.fecha);
                parametros.put("desayuno", item.desayuno);
                parametros.put("almuerzo_entrada", item.almEntrada);
                parametros.put("almuerzo_postre", item.almPostre);
                parametros.put("almuerzo", item.almuerzo);
                parametros.put("almuerzo_bebida", item.almBebida);
                parametros.put("cena_entrada", item.cenEntrada);
                parametros.put("cena_postre", item.cenPostre);
                parametros.put("cena", item.cena);
                parametros.put("cena_bebida", item.cenBebida);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Actualiza un menú diario existente en el servidor.
     */
    public void updateMenuHorario(@NonNull MenuHorarioItem item,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_EDITAR_MENU);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    String msg = ApiResponseParser.extractMessage(response, "OPERACION EXITOSA");
                    if (ApiResponseParser.isSuccessResponse(response)) {
                        callback.onResult(Resource.success(msg));
                    } else {
                        callback.onResult(Resource.error(msg));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo actualizar el menú");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_menu", item.menuId);
                parametros.put("fecha", item.fecha);
                parametros.put("desayuno", item.desayuno);
                parametros.put("almuerzo_entrada", item.almEntrada);
                parametros.put("almuerzo_postre", item.almPostre);
                parametros.put("almuerzo", item.almuerzo);
                parametros.put("almuerzo_bebida", item.almBebida);
                parametros.put("cena_entrada", item.cenEntrada);
                parametros.put("cena_postre", item.cenPostre);
                parametros.put("cena", item.cena);
                parametros.put("cena_bebida", item.cenBebida);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Elimina el menú diario indicado por su identificador en el servidor.
     */
    public void deleteMenuHorario(@NonNull String idMenu,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_ELIMINAR_MENU);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    String msg = ApiResponseParser.extractMessage(response, "OPERACION EXITOSA");
                    if (ApiResponseParser.isSuccessResponse(response)) {
                        callback.onResult(Resource.success(msg));
                    } else {
                        callback.onResult(Resource.error(msg));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo eliminar el menú");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_menu", idMenu);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Consulta una página de menús registrados en el servidor.
     */
    public void fetchMenuHorarioPage(int page,
                                     int limit,
                                     @Nullable Object tag,
                                     @NonNull ResultCallback<PaginatedResult<MenuHorarioItem>> callback) {
        String url = Uri.parse(apiConfig.endpoint(ENDPOINT_REPORTE_HORARIO)).buildUpon()
                .appendQueryParameter("paginated", "1")
                .appendQueryParameter("page", String.valueOf(page))
                .appendQueryParameter("limit", String.valueOf(limit))
                .build()
                .toString();
        volleyClient.enqueuePaginatedGet(
                url,
                MenuHorarioItem::fromJsonObject,
                "ERROR EN LA BUSQUEDA",
                tag,
                callback
        );
    }

    /**
     * Cancela todas las peticiones de red pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
