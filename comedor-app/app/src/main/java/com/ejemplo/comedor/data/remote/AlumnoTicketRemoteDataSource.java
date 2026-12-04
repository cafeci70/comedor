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
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.model.TicketReporte;
import com.ejemplo.comedor.data.model.TicketTipo;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Origen de datos remoto para operaciones y reportes de tickets del alumno.
 */
public class AlumnoTicketRemoteDataSource {

    private static final String ENDPOINT_REPORTE_STOCK = "/comedor-api/alumno/reportes/reporte_stock.php";
    private static final String ENDPOINT_COMPROBAR_MENU = "/comedor-api/alumno/acciones/comprobar_si_hay_menu.php";
    private static final String ENDPOINT_COMPROBAR_COMPRA = "/comedor-api/alumno/acciones/comprobar_si_compro.php?alum_id=";
    private static final String ENDPOINT_REPORTE_SALDO = "/comedor-api/alumno/reportes/reporte_saldo.php?id_alumno=";

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public AlumnoTicketRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Consulta el ticket comprado del día para el alumno y tipo de comida indicados.
     */
    public void fetchTicketReporte(@NonNull TicketTipo tipo,
                                   @NonNull String alumnoId,
                                   @NonNull String alumnoCodigo,
                                   @Nullable Object tag,
                                   @NonNull ResultCallback<TicketReporte> callback) {
        String url = apiConfig.endpoint(
                tipo.getReporteEndpointPath() + "?id_alumno=" + Uri.encode(alumnoId)
        );
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    if (response == null || response.length() == 0) {
                        callback.onResult(Resource.error("No se encontró ticket para hoy"));
                        return;
                    }
                    try {
                        JSONObject jsonObject = response.getJSONObject(0);
                        String compId = jsonObject.getString("comp_id");
                        String compQr = jsonObject.optString("comp_qr", "");
                        String compFecha = jsonObject.getString("comp_fecha");
                        String nombreAlumno = jsonObject.getString("alum_nombres");

                        StringBuilder menuBuilder = new StringBuilder();
                        if (tipo.getEntradaField() != null) {
                            menuBuilder.append("Entrada: ")
                                    .append(jsonObject.optString(tipo.getEntradaField(), "---"))
                                    .append("\n");
                        }
                        if (tipo.getPostreField() != null) {
                            menuBuilder.append("Postre: ")
                                    .append(jsonObject.optString(tipo.getPostreField(), "---"))
                                    .append("\n");
                        }
                        String plato = jsonObject.getString(tipo.getPlatoPrincipalField());
                        menuBuilder.append(tipo.getLabel()).append(": ").append(plato);
                        if (tipo.getBebidaField() != null) {
                            menuBuilder.append("\nBebida: ")
                                    .append(jsonObject.optString(tipo.getBebidaField(), "---"));
                        }
                        String menuResumen = menuBuilder.toString();

                        String serverQrPayload = jsonObject.isNull("qr_payload")
                                ? ""
                                : jsonObject.optString("qr_payload", "").trim();
                        String qrPayload;
                        if (!serverQrPayload.isEmpty()) {
                            qrPayload = serverQrPayload;
                        } else {
                            qrPayload = "TICKET:" + compId
                                    + "|ALUMNO:" + alumnoId
                                    + "|CODIGO:" + alumnoCodigo
                                    + "|TIPO:" + tipo.getLabel().toUpperCase(Locale.ROOT)
                                    + "|FECHA:" + compFecha;
                            if (!compQr.isEmpty() && !"####".equals(compQr)) {
                                qrPayload += "|TOKEN:" + compQr;
                            }
                        }

                        String estadoTicket = jsonObject.isNull("estado_ticket")
                                ? "pendiente"
                                : jsonObject.optString("estado_ticket", "pendiente");
                        String validadoEn = jsonObject.isNull("validado_en")
                                ? ""
                                : jsonObject.optString("validado_en", "");
                        String horaInicio = jsonObject.isNull("hora_inicio")
                                ? ""
                                : jsonObject.optString("hora_inicio", "");
                        String horaFin = jsonObject.isNull("hora_fin")
                                ? ""
                                : jsonObject.optString("hora_fin", "");

                        callback.onResult(Resource.success(new TicketReporte(
                                compId,
                                compFecha,
                                nombreAlumno,
                                menuResumen,
                                qrPayload,
                                estadoTicket,
                                validadoEn,
                                horaInicio,
                                horaFin,
                                null
                        )));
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

        enqueueWithTag(request, tag);
    }

    /**
     * Comprueba si existe menú disponible para hoy.
     */
    public void checkHayMenu(@Nullable Object tag,
                             @NonNull ResultCallback<Boolean> callback) {
        String url = apiConfig.endpoint(ENDPOINT_COMPROBAR_MENU);
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> callback.onResult(Resource.success(response != null && response.length() > 0)),
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.success(false));
                }
        );
        enqueueWithTag(request, tag);
    }

    /**
     * Obtiene el stock disponible para hoy según tipo de ticket y condición de beca;
     * devuelve data=null si no hay venta registrada.
     */
    public void fetchStockDisponible(@NonNull TicketTipo tipo,
                                     boolean esBecado,
                                     @Nullable Object tag,
                                     @NonNull ResultCallback<Integer> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REPORTE_STOCK);
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    if (response == null || response.length() == 0) {
                        callback.onResult(Resource.success(null));
                        return;
                    }
                    try {
                        JSONObject jsonObject = response.getJSONObject(0);
                        String stockKey = esBecado
                                ? tipo.getStockBecadoField()
                                : tipo.getStockRegularField();
                        String stockText = jsonObject.getString(stockKey);
                        callback.onResult(Resource.success(NumberUtils.parseIntOrDefault(stockText, 0)));
                    } catch (JSONException e) {
                        callback.onResult(Resource.error(e.getMessage()));
                    }
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.success(null));
                }
        );
        enqueueWithTag(request, tag);
    }

    /**
     * Verifica si el alumno ya compró el ticket del día para el tipo indicado.
     */
    public void checkSiCompro(@NonNull TicketTipo tipo,
                              @NonNull String alumnoId,
                              @Nullable Object tag,
                              @NonNull ResultCallback<Boolean> callback) {
        String url = apiConfig.endpoint(ENDPOINT_COMPROBAR_COMPRA + Uri.encode(alumnoId));
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    boolean comprado = false;
                    if (response != null) {
                        for (int i = 0; i < response.length(); i++) {
                            try {
                                JSONObject jsonObject = response.getJSONObject(i);
                                String estado = jsonObject.getString(tipo.getCompraCheckField());
                                if ("si".equals(estado)) {
                                    comprado = true;
                                    break;
                                }
                            } catch (JSONException e) {
                                callback.onResult(Resource.error(e.getMessage()));
                                return;
                            }
                        }
                    }
                    callback.onResult(Resource.success(comprado));
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.error("No se pudo verificar la compra"));
                }
        );
        enqueueWithTag(request, tag);
    }

    /**
     * Registra la compra diaria del ticket (almuerzo o cena) en el servidor.
     */
    public void registrarCompra(@NonNull TicketTipo tipo,
                                @NonNull String alumnoCodigo,
                                @Nullable Object tag,
                                @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(tipo.getRegistrarCompraPath());
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    if (!ApiResponseParser.isSuccessResponse(response)) {
                        String msg = ApiResponseParser.extractMessage(response, "No se pudo registrar la compra");
                        callback.onResult(Resource.error(msg));
                        return;
                    }
                    String msg = ApiResponseParser.extractMessage(response, "OPERACION EXITOSA");
                    callback.onResult(Resource.success(msg));
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String msg = ApiResponseParser.extractErrorMessage(error, "No se pudo procesar la compra");
                    callback.onResult(Resource.error(msg));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("alum_codigo", alumnoCodigo);
                return parametros;
            }
        };
        enqueueWithTag(request, tag);
    }

    /**
     * Consulta el saldo actualizado del alumno.
     */
    public void fetchSaldoAlumno(@NonNull String alumnoId,
                                 @Nullable Object tag,
                                 @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(ENDPOINT_REPORTE_SALDO + Uri.encode(alumnoId));
        Utf8JsonArrayRequest request = new Utf8JsonArrayRequest(
                url,
                response -> {
                    if (response != null && response.length() > 0) {
                        try {
                            String saldo = response.getJSONObject(0).getString("alum_saldo");
                            callback.onResult(Resource.success(saldo));
                            return;
                        } catch (JSONException ignored) {
                        }
                    }
                    callback.onResult(Resource.error(null));
                },
                error -> {
                    if (ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    callback.onResult(Resource.error(null));
                }
        );
        enqueueWithTag(request, tag);
    }

    private <T> void enqueueWithTag(@NonNull Request<T> request, @Nullable Object tag) {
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
