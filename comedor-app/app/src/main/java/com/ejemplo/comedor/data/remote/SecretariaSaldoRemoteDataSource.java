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
import com.ejemplo.comedor.data.model.AlumnoResumen;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.SaldoMovimiento;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

/**
 * Origen de datos remoto para consultas y operaciones de saldo de alumnos en secretaría.
 */
public class SecretariaSaldoRemoteDataSource {

    private static final String ENDPOINT_REPORTE_ALUMNO = "/comedor-api/secretaria/reportes/reporte_alumno.php?alum_codigo=";
    private static final String ENDPOINT_NOMBRE_ALUMNO = "/comedor-api/secretaria/reportes/reporte_nombre_alumno.php?alum_codigo=";
    private static final String ENDPOINT_ES_BECADO = "/comedor-api/secretaria/acciones/comprobar_si_es_becado.php?alum_codigo=";
    private static final String ENDPOINT_GENERAR_RECARGA = "/comedor-api/secretaria/registros/generar_recarga.php";
    private static final String ENDPOINT_EDITAR_SALDO = "/comedor-api/secretaria/acciones/accion_alumno_saldo_editar.php";
    private static final String ENDPOINT_MOVIMIENTOS_SALDO = "/comedor-api/secretaria/reportes/reporte_movimientos_saldo.php";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public SecretariaSaldoRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Busca la información de un alumno por su código universitario.
     */
    public void fetchAlumnoByCodigo(@NonNull String codigo,
                                    @Nullable Object tag,
                                    @NonNull ResultCallback<AlumnoResumen> callback) {
        enqueueArrayLookup(
                ENDPOINT_REPORTE_ALUMNO + Uri.encode(codigo),
                "ALUMNO NO ENCONTRADO",
                "ERROR EN LA BUSQUEDA",
                tag,
                response -> callback.onResult(Resource.success(
                        AlumnoResumen.fromJsonObject(response.getJSONObject(response.length() - 1))
                )),
                callback
        );
    }

    /**
     * Consulta el nombre del alumno por código; devuelve data=null si no existe en BD.
     */
    public void fetchAlumnoNombre(@NonNull String codigo,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_NOMBRE_ALUMNO + Uri.encode(codigo));
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    if (response == null || response.length() == 0) {
                        callback.onResult(Resource.success(null));
                        return;
                    }
                    try {
                        String nombre = response.getJSONObject(response.length() - 1).getString("alum_nombres");
                        callback.onResult(Resource.success(nombre));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error(e.getMessage()));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.error(null));
                }
        );

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Comprueba si el alumno indicado tiene condición de becado ("si" / "no").
     */
    public void fetchAlumnoBecado(@NonNull String codigo,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<Boolean> callback) {
        enqueueArrayLookup(
                ENDPOINT_ES_BECADO + Uri.encode(codigo),
                "ALUMNO NO ENCONTRADO",
                "ALUMNO NO ENCONTRADO",
                tag,
                response -> {
                    String becado = response.getJSONObject(response.length() - 1).getString("alum_beca");
                    callback.onResult(Resource.success("si".equals(becado)));
                },
                callback
        );
    }

    /**
     * Registra una recarga de saldo para un alumno no becado.
     */
    public void generarRecarga(@NonNull String alumCodigo,
                               @NonNull String saldo,
                               @Nullable Object tag,
                               @NonNull ResultCallback<String> callback) {
        postSaldoUpdate(ENDPOINT_GENERAR_RECARGA, alumCodigo, saldo, "No se pudo realizar la recarga", tag, callback);
    }

    /**
     * Actualiza el saldo de un alumno existente en el servidor.
     */
    public void updateAlumnoSaldo(@NonNull String alumCodigo,
                                  @NonNull String saldo,
                                  @Nullable Object tag,
                                  @NonNull ResultCallback<String> callback) {
        postSaldoUpdate(ENDPOINT_EDITAR_SALDO, alumCodigo, saldo, "No se pudo actualizar el saldo", tag, callback);
    }

    private void postSaldoUpdate(@NonNull String endpointPath,
                                 @NonNull String alumCodigo,
                                 @NonNull String saldo,
                                 @NonNull String errorFallback,
                                 @Nullable Object tag,
                                 @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(endpointPath);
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
                    String message = ApiResponseParser.extractErrorMessage(error, errorFallback);
                    callback.onResult(Resource.error(message));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("alum_codigo", alumCodigo);
                parametros.put("saldo", saldo);
                return parametros;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    private <T> void enqueueArrayLookup(@NonNull String relativePath,
                                        @NonNull String emptyMessage,
                                        @NonNull String errorFallback,
                                        @Nullable Object tag,
                                        @NonNull JsonArrayMapper mapper,
                                        @NonNull ResultCallback<T> callback) {
        String url = apiConfig.endpoint(relativePath);
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    if (response == null || response.length() == 0) {
                        callback.onResult(Resource.error(emptyMessage));
                        return;
                    }
                    try {
                        mapper.onArray(response);
                    } catch (JSONException e) {
                        callback.onResult(Resource.error(e.getMessage()));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String message = ApiResponseParser.extractErrorMessage(error, errorFallback);
                    callback.onResult(Resource.error(message));
                }
        );

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    private interface JsonArrayMapper {
        void onArray(@NonNull JSONArray response) throws JSONException;
    }

    /**
     * Consulta los movimientos auditables de saldo de un alumno de forma paginada.
     */
    public void fetchMovimientosSaldo(@NonNull String alumCodigo,
                                      int page,
                                      int limit,
                                      @Nullable Object tag,
                                      @NonNull ResultCallback<PaginatedResult<SaldoMovimiento>> callback) {
        String url = Uri.parse(apiConfig.endpoint(ENDPOINT_MOVIMIENTOS_SALDO)).buildUpon()
                .appendQueryParameter("alum_codigo", alumCodigo)
                .appendQueryParameter("page", String.valueOf(page))
                .appendQueryParameter("limit", String.valueOf(limit))
                .build()
                .toString();
        volleyClient.enqueuePaginatedGet(
                url,
                SaldoMovimiento::fromJson,
                "No se pudo cargar el historial de saldo",
                tag,
                callback
        );
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        volleyClient.cancelAll(tag);
    }
}
