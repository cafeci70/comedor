package com.ejemplo.comedor.core.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.NetworkResponse;
import com.android.volley.ParseError;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;

/**
 * Subclase de {@link JsonArrayRequest} que decodifica arreglos JSON en UTF-8 por defecto.
 */
public class Utf8JsonArrayRequest extends JsonArrayRequest {

    public Utf8JsonArrayRequest(@NonNull String url,
                                @NonNull Response.Listener<JSONArray> listener,
                                @Nullable Response.ErrorListener errorListener) {
        super(url, listener, errorListener);
    }

    @Override
    protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
        try {
            String jsonString = Utf8StringRequest.decodeResponse(response.data, response.headers);
            return Response.success(new JSONArray(jsonString), HttpHeaderParser.parseCacheHeaders(response));
        } catch (JSONException je) {
            return Response.error(new ParseError(je));
        }
    }
}
