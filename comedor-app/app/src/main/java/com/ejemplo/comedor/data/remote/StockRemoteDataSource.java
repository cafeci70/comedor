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
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.StockItem;

import org.json.JSONException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Origen de datos remoto encargado de las operaciones sobre el stock de becados.
 */
public class StockRemoteDataSource {

    private static final String ENDPOINT_REGISTRAR_STOCK = "/comedor-api/secretaria/registros/stock_becados.php";
    private static final String ENDPOINT_REPORTE_STOCK = "/comedor-api/secretaria/reportes/reporte_stock.php";
    private static final String ENDPOINT_EDITAR_STOCK = "/comedor-api/secretaria/acciones/accion_stock_editar.php";
    private static final String ENDPOINT_ELIMINAR_STOCK = "/comedor-api/secretaria/acciones/accion_stock_eliminar.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public StockRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Consulta la lista de periodos de stock de becados registrados en el servidor.
     */
    public void fetchStockList(@Nullable Object tag,
                               @NonNull ResultCallback<List<StockItem>> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REPORTE_STOCK);
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    try {
                        List<StockItem> items = StockItem.fromJsonArray(response);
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
     * Registra un nuevo periodo y cantidad de stock de becados en el servidor.
     */
    public void registerStock(@NonNull String periodo,
                              @NonNull String becados,
                              @Nullable Object tag,
                              @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REGISTRAR_STOCK);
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
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo registrar el stock");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("periodo", periodo);
                parametros.put("becados", becados);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Actualiza un registro de stock existente en el servidor.
     */
    public void updateStock(@NonNull String idStock,
                            @NonNull String periodo,
                            @NonNull String becados,
                            @Nullable Object tag,
                            @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_EDITAR_STOCK);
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
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo actualizar el stock");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_stock", idStock);
                parametros.put("periodo", periodo);
                parametros.put("becados", becados);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Elimina el registro de stock indicado por su identificador.
     */
    public void deleteStock(@NonNull String idStock,
                            @Nullable Object tag,
                            @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_ELIMINAR_STOCK);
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
                    String message = ApiResponseParser.extractErrorMessage(error, "No se pudo eliminar el stock");
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_stock", idStock);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Consulta una página de periodos de stock de becados en el servidor.
     */
    public void fetchStockListPage(int page,
                                   int limit,
                                   @Nullable Object tag,
                                   @NonNull ResultCallback<PaginatedResult<StockItem>> callback) {
        String url = Uri.parse(apiConfig.endpoint(ENDPOINT_REPORTE_STOCK)).buildUpon()
                .appendQueryParameter("paginated", "1")
                .appendQueryParameter("page", String.valueOf(page))
                .appendQueryParameter("limit", String.valueOf(limit))
                .build()
                .toString();
        volleyClient.enqueuePaginatedGet(
                url,
                StockItem::fromJsonObject,
                "ERROR EN LA BUSQUEDA",
                tag,
                callback
        );
    }

    /**
     * Cancela las peticiones de red pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
