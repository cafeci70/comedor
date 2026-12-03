package com.ejemplo.comedor.core.network;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.data.model.PaginatedResult;

import org.json.JSONException;

/**
 * Cliente HTTP basado en Volley que envuelve {@link VolleySingleton} para mantener
 * una única cola de peticiones y almacén de cookies compartido.
 */
public class VolleyClient {

    private final VolleySingleton volleySingleton;

    public VolleyClient(@NonNull Context context) {
        this.volleySingleton = VolleySingleton.getInstance(context.getApplicationContext());
    }

    /**
     * Encola una petición HTTP en la cola compartida de Volley.
     */
    public <T> void enqueue(@NonNull Request<T> request) {
        volleySingleton.addToRequestQueue(request);
    }

    /**
     * Ejecuta un GET sobre un endpoint paginado y construye un {@link PaginatedResult}.
     */
    public <T> void enqueuePaginatedGet(@NonNull String url,
                                          @NonNull PaginatedResult.ItemParser<T> parser,
                                          @NonNull String errorFallback,
                                          @Nullable Object tag,
                                          @NonNull ResultCallback<PaginatedResult<T>> callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        callback.onResult(Resource.success(PaginatedResult.fromJson(response, parser)));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error(errorFallback));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.error(
                            ApiResponseParser.extractErrorMessage(error, errorFallback)
                    ));
                }
        );
        if (tag != null) {
            request.setTag(tag);
        }
        enqueue(request);
    }

    /**
     * Cancela todas las peticiones pendientes asociadas a la etiqueta indicada.
     */
    public void cancelAll(@NonNull Object tag) {
        volleySingleton.getRequestQueue().cancelAll(tag);
    }

    /**
     * Limpia las cookies de sesión almacenadas por Volley.
     */
    public void clearCookies() {
        volleySingleton.clearCookies();
    }
}
