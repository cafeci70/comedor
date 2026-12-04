package com.ejemplo.comedor.core.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.NetworkResponse;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Subclase de {@link StringRequest} que decodifica las respuestas HTTP en UTF-8 por defecto,
 * evitando la interpretación ISO-8859-1 de Volley cuando un servidor o error omite el charset.
 */
public class Utf8StringRequest extends StringRequest {

    public Utf8StringRequest(int method,
                             @NonNull String url,
                             @NonNull Response.Listener<String> listener,
                             @Nullable Response.ErrorListener errorListener) {
        super(method, url, listener, errorListener);
    }

    @Override
    protected Response<String> parseNetworkResponse(NetworkResponse response) {
        String parsed = decodeResponse(response.data, response.headers);
        return Response.success(parsed, HttpHeaderParser.parseCacheHeaders(response));
    }

    /**
     * Decodifica los bytes recibidos usando el charset indicado por la cabecera HTTP o UTF-8 por defecto.
     */
    @NonNull
    public static String decodeResponse(@NonNull byte[] data, @Nullable Map<String, String> headers) {
        String charset = headers != null
                ? HttpHeaderParser.parseCharset(headers, StandardCharsets.UTF_8.name())
                : StandardCharsets.UTF_8.name();
        try {
            return new String(data, charset);
        } catch (UnsupportedEncodingException e) {
            return new String(data, StandardCharsets.UTF_8);
        }
    }
}
