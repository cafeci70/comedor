package com.ejemplo.comedor.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8JsonObjectRequest;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.model.TurnosConfig;

/**
 * Origen de datos remoto para consultar el estado de habilitación de los turnos
 * (desayuno, almuerzo y cena) configurado por el administrador.
 */
public class TurnosRemoteDataSource {

    private static final String ENDPOINT_COMPROBAR_TURNOS = "/comedor-api/comprobar_turnos.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public TurnosRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Consulta en el servidor qué turnos se encuentran habilitados.
     */
    public void fetchTurnos(@Nullable Object tag,
                            @NonNull ResultCallback<TurnosConfig> callback) {
        String url = apiConfig.endpoint(ENDPOINT_COMPROBAR_TURNOS);
        Utf8JsonObjectRequest request = new Utf8JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> callback.onResult(Resource.success(TurnosConfig.fromJson(response))),
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(
                            error,
                            "No se pudo consultar la configuración de turnos."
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
     * Cancela las peticiones pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
