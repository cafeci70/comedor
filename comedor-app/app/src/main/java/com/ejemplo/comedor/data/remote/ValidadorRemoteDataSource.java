package com.ejemplo.comedor.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8JsonObjectRequest;
import com.ejemplo.comedor.core.network.Utf8StringRequest;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.model.EntregasResumen;
import com.ejemplo.comedor.data.model.ValidacionQrResult;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Origen de datos remoto exclusivo del rol Validador de Comedor
 * (validación/canje de tickets QR en puerta y resumen en vivo de entregas).
 */
public class ValidadorRemoteDataSource {

    private static final String ENDPOINT_VALIDAR_QR = "/comedor-api/validador/validar_qr.php";
    private static final String ENDPOINT_RESUMEN_ENTREGAS = "/comedor-api/validador/resumen_entregas.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public ValidadorRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Valida y marca como usado un ticket QR (o código de alumno) en el servidor.
     */
    public void validarQr(@NonNull String turno,
                          @Nullable String qrPayload,
                          @Nullable String codigoManual,
                          @Nullable Object tag,
                          @NonNull ResultCallback<ValidacionQrResult> callback) {
        String url = apiConfig.endpoint(ENDPOINT_VALIDAR_QR);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                rawResponse -> {
                    try {
                        JSONObject json = new JSONObject(rawResponse);
                        callback.onResult(Resource.success(ValidacionQrResult.fromJson(json)));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error("No se pudo interpretar la respuesta de validación."));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String msg = ApiResponseParser.extractErrorMessage(
                            error,
                            "No se pudo validar el ticket en el servidor."
                    );
                    callback.onResult(Resource.error(msg));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("turno", turno);
                if (qrPayload != null && !qrPayload.trim().isEmpty()) {
                    params.put("qr", qrPayload.trim());
                }
                if (codigoManual != null && !codigoManual.trim().isEmpty()) {
                    params.put("codigo", codigoManual.trim());
                }
                return params;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Obtiene el resumen de entregas del día (usados, pendientes, vencidos) para puerta.
     */
    public void fetchResumenEntregas(@Nullable Object tag,
                                     @NonNull ResultCallback<EntregasResumen> callback) {
        String url = apiConfig.endpoint(ENDPOINT_RESUMEN_ENTREGAS);
        Utf8JsonObjectRequest request = new Utf8JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> callback.onResult(Resource.success(EntregasResumen.fromJson(response))),
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String msg = ApiResponseParser.extractErrorMessage(
                            error,
                            "No se pudo cargar el control de entregas."
                    );
                    callback.onResult(Resource.error(msg));
                }
        );

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta dada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
