package com.ejemplo.comedor.core.network;

import com.android.volley.VolleyError;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/**
 * Utilidades puras para interpretar respuestas JSON y códigos de error HTTP
 * devueltos por los endpoints de comedor-api, sin dependencias de la capa de UI.
 */
public final class ApiResponseParser {

    private ApiResponseParser() {
    }

    /**
     * Devuelve {@code true} cuando el objeto JSON de respuesta indica éxito
     * (o cuando la respuesta no incluye la bandera "ok").
     */
    public static boolean isSuccessResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(response);
            return obj.optBoolean("ok", true);
        } catch (JSONException e) {
            return true;
        }
    }

    /**
     * Extrae el campo "mensaje" de una respuesta JSON o devuelve {@code fallback}.
     */
    public static String extractMessage(String response, String fallback) {
        if (response == null || response.trim().isEmpty()) {
            return fallback;
        }
        try {
            JSONObject obj = new JSONObject(response);
            String msg = obj.optString("mensaje", "").trim();
            return msg.isEmpty() ? fallback : msg;
        } catch (JSONException e) {
            return fallback;
        }
    }

    /**
     * Extrae un mensaje legible desde el cuerpo JSON de un {@link VolleyError},
     * o devuelve {@code fallback} si no hay mensaje disponible.
     */
    public static String extractErrorMessage(VolleyError error, String fallback) {
        if (error != null && error.networkResponse != null && error.networkResponse.data != null) {
            String body = new String(error.networkResponse.data, StandardCharsets.UTF_8).trim();
            if (!body.isEmpty()) {
                try {
                    JSONObject obj = new JSONObject(body);
                    String msg = obj.optString("mensaje", "").trim();
                    if (!msg.isEmpty()) {
                        return msg;
                    }
                } catch (JSONException ignored) {
                }
            }
        }
        return fallback;
    }

    /**
     * Devuelve {@code true} cuando el servidor respondió con HTTP 401 No autorizado.
     */
    public static boolean isUnauthorized(VolleyError error) {
        return error != null && error.networkResponse != null && error.networkResponse.statusCode == 401;
    }
}
