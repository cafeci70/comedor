package com.ejemplo.comedor.data.remote;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8JsonObjectRequest;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.model.ResumenVentas;

import org.json.JSONException;

/**
 * Origen de datos remoto encargado de consultar el resumen diario de ventas para Secretaría.
 */
public class SecretariaReportesRemoteDataSource {

    private static final String ENDPOINT_RESUMEN_VENTAS = "/comedor-api/secretaria/reportes/resumen_ventas.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public SecretariaReportesRemoteDataSource(@NonNull VolleyClient volleyClient,
                                              @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Consulta en el servidor el resumen diario de ventas de almuerzo y cena.
     * Si {@code fecha} es null o vacía, el servidor resuelve la fecha actual.
     */
    public void fetchResumenVentas(@Nullable String fecha,
                                   @Nullable Object tag,
                                   @NonNull ResultCallback<ResumenVentas> callback) {
        Uri.Builder builder = Uri.parse(apiConfig.endpoint(ENDPOINT_RESUMEN_VENTAS)).buildUpon();
        if (fecha != null && !fecha.trim().isEmpty()) {
            builder.appendQueryParameter("fecha", fecha.trim());
        }

        Utf8JsonObjectRequest request = new Utf8JsonObjectRequest(
                Request.Method.GET,
                builder.build().toString(),
                null,
                response -> {
                    try {
                        callback.onResult(Resource.success(ResumenVentas.fromJson(response)));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error("No se pudo interpretar el resumen de ventas."));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(
                            error,
                            "No se pudo cargar el resumen de ventas."
                    );
                    callback.onResult(Resource.error(message));
                }
        );

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Cancela las peticiones de red pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
