package com.ejemplo.comedor.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8StringRequest;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.data.model.ValidadorSession;
import com.ejemplo.comedor.data.repository.AuthRepository;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Origen de datos remoto encargado de la autenticación unificada y cierre de sesión de la app.
 */
public class AuthRemoteDataSource {

    private static final String ENDPOINT_LOGIN = "/comedor-api/iniciar_sesion.php";
    private static final String ENDPOINT_CERRAR_SESION = "/comedor-api/cerrar_sesion.php";
    private static final String ENDPOINT_CAMBIAR_CLAVE = "/comedor-api/cambiar_clave.php";
    private static final String ENDPOINT_CONFIRMAR_RECUPERACION = "/comedor-api/confirmar_recuperacion.php";

    /**
     * Resultado crudo devuelto por el endpoint unificado {@code iniciar_sesion.php}.
     */
    public static final class LoginResult {

        @NonNull
        private final AuthRepository.LoginRole role;
        @Nullable
        private final AlumnoSession alumnoSession;
        @Nullable
        private final SecretariaSession secretariaSession;
        @Nullable
        private final ValidadorSession validadorSession;

        private LoginResult(@NonNull AuthRepository.LoginRole role,
                            @Nullable AlumnoSession alumnoSession,
                            @Nullable SecretariaSession secretariaSession,
                            @Nullable ValidadorSession validadorSession) {
            this.role = role;
            this.alumnoSession = alumnoSession;
            this.secretariaSession = secretariaSession;
            this.validadorSession = validadorSession;
        }

        public static LoginResult forAlumno(@NonNull AlumnoSession session) {
            return new LoginResult(AuthRepository.LoginRole.ALUMNO, session, null, null);
        }

        public static LoginResult forSecretaria(@NonNull SecretariaSession session) {
            return new LoginResult(AuthRepository.LoginRole.SECRETARIA, null, session, null);
        }

        public static LoginResult forValidador(@NonNull ValidadorSession session) {
            return new LoginResult(AuthRepository.LoginRole.VALIDADOR, null, null, session);
        }

        @NonNull
        public AuthRepository.LoginRole getRole() {
            return role;
        }

        @Nullable
        public AlumnoSession getAlumnoSession() {
            return alumnoSession;
        }

        @Nullable
        public SecretariaSession getSecretariaSession() {
            return secretariaSession;
        }

        @Nullable
        public ValidadorSession getValidadorSession() {
            return validadorSession;
        }
    }

    private final VolleyClient volleyClient;
    private final ApiConfig apiConfig;

    public AuthRemoteDataSource(@NonNull VolleyClient volleyClient, @NonNull ApiConfig apiConfig) {
        this.volleyClient = volleyClient;
        this.apiConfig = apiConfig;
    }

    /**
     * Autentica al usuario contra el endpoint unificado {@code iniciar_sesion.php},
     * resolviendo el rol y su perfil directamente desde la respuesta del servidor.
     */
    public void login(@NonNull String codigo,
                      @NonNull String clave,
                      @Nullable Object tag,
                      @NonNull ResultCallback<LoginResult> callback) {
        String url = apiConfig.endpoint(ENDPOINT_LOGIN);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                rawResponse -> {
                    try {
                        JSONObject root = new JSONObject(rawResponse);
                        if (!root.optBoolean("ok", false)) {
                            String msg = root.optString("mensaje", "Datos inválidos");
                            callback.onResult(Resource.error(msg));
                            return;
                        }
                        String role = optStringSafe(root, "role");
                        JSONObject perfil = root.optJSONObject("perfil");
                        if (perfil == null) {
                            callback.onResult(Resource.error("Perfil de usuario incompleto"));
                            return;
                        }

                        if ("alumno".equals(role)) {
                            AlumnoSession session = parseAlumnoSession(perfil);
                            if (session.getId() == null || session.getId().isEmpty()
                                    || session.getCodigo() == null || session.getCodigo().isEmpty()) {
                                callback.onResult(Resource.error("Datos inválidos"));
                                return;
                            }
                            callback.onResult(Resource.success(LoginResult.forAlumno(session)));
                        } else if ("secretaria".equals(role)) {
                            SecretariaSession session = parseSecretariaSession(codigo, perfil);
                            if (session.getNombre() == null || session.getNombre().isEmpty()) {
                                callback.onResult(Resource.error("Datos inválidos"));
                                return;
                            }
                            callback.onResult(Resource.success(LoginResult.forSecretaria(session)));
                        } else if ("validador".equals(role)) {
                            ValidadorSession session = parseValidadorSession(codigo, perfil);
                            if (session.getNombre() == null || session.getNombre().isEmpty()) {
                                callback.onResult(Resource.error("Datos inválidos"));
                                return;
                            }
                            callback.onResult(Resource.success(LoginResult.forValidador(session)));
                        } else {
                            callback.onResult(Resource.error("Rol no autorizado para la aplicación"));
                        }
                    } catch (JSONException e) {
                        callback.onResult(Resource.error("Error al leer los datos de sesión"));
                    }
                },
                error -> {
                    String msg = ApiResponseParser.extractErrorMessage(error, "Datos inválidos o error de conexión");
                    callback.onResult(Resource.error(msg));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("codigo", codigo);
                params.put("clave", clave);
                return params;
            }
        };

        if (tag != null) {
            request.setTag(tag);
        }
        volleyClient.enqueue(request);
    }

    /**
     * Solicita al servidor la invalidación de la sesión actual y limpia las cookies de Volley.
     */
    public void logout(@NonNull Runnable onComplete) {
        String url = apiConfig.endpoint(ENDPOINT_CERRAR_SESION);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    volleyClient.clearCookies();
                    onComplete.run();
                },
                error -> {
                    volleyClient.clearCookies();
                    onComplete.run();
                }
        );
        volleyClient.enqueue(request);
    }

    /**
     * Solicita el cambio de contraseña para la sesión móvil autenticada actual.
     */
    public void cambiarClave(@NonNull String claveActual,
                             @NonNull String claveNueva,
                             @NonNull String claveConfirmar,
                             @Nullable Object tag,
                             @NonNull ResultCallback<String> callback) {
        Map<String, String> params = new HashMap<>();
        params.put("clave_actual", claveActual);
        params.put("clave_nueva", claveNueva);
        params.put("clave_confirmar", claveConfirmar);
        postPasswordOperation(
                ENDPOINT_CAMBIAR_CLAVE,
                params,
                true,
                "No se pudo actualizar la contraseña.",
                tag,
                callback
        );
    }

    /**
     * Restablece la contraseña validando un código temporal (OTP) emitido en el panel web.
     */
    public void confirmarRecuperacion(@NonNull String codigo,
                                      @NonNull String otp,
                                      @NonNull String claveNueva,
                                      @NonNull String claveConfirmar,
                                      @Nullable Object tag,
                                      @NonNull ResultCallback<String> callback) {
        Map<String, String> params = new HashMap<>();
        params.put("codigo", codigo);
        params.put("otp", otp);
        params.put("clave_nueva", claveNueva);
        params.put("clave_confirmar", claveConfirmar);
        postPasswordOperation(
                ENDPOINT_CONFIRMAR_RECUPERACION,
                params,
                false,
                "No se pudo restablecer la contraseña.",
                tag,
                callback
        );
    }

    private void postPasswordOperation(@NonNull String endpointPath,
                                       @NonNull Map<String, String> bodyParams,
                                       boolean detectUnauthorized,
                                       @NonNull String errorFallback,
                                       @Nullable Object tag,
                                       @NonNull ResultCallback<String> callback) {
        String url = apiConfig.endpoint(endpointPath);
        Utf8StringRequest request = new Utf8StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    String msg = ApiResponseParser.extractMessage(response, "Operación completada.");
                    if (ApiResponseParser.isSuccessResponse(response)) {
                        callback.onResult(Resource.success(msg));
                    } else {
                        callback.onResult(Resource.error(msg));
                    }
                },
                error -> {
                    if (detectUnauthorized && ApiResponseParser.isUnauthorized(error)) {
                        callback.onResult(Resource.unauthorized("Sesión expirada. Inicia sesión nuevamente."));
                        return;
                    }
                    String msg = ApiResponseParser.extractErrorMessage(error, errorFallback);
                    callback.onResult(Resource.error(msg));
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                return bodyParams;
            }
        };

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

    @NonNull
    private AlumnoSession parseAlumnoSession(@NonNull JSONObject obj) {
        return new AlumnoSession(
                optStringSafe(obj, "alum_id"),
                optStringSafe(obj, "alum_codigo"),
                optStringSafe(obj, "alum_nombres"),
                optStringSafe(obj, "alum_apellido_pa"),
                optStringSafe(obj, "alum_apellido_ma"),
                optStringSafe(obj, "alum_correo"),
                optStringSafe(obj, "alum_celular"),
                optStringSafe(obj, "alum_saldo"),
                optStringSafe(obj, "alum_beca")
        );
    }

    @NonNull
    private SecretariaSession parseSecretariaSession(@NonNull String fallbackCodigo,
                                                     @NonNull JSONObject obj) {
        String codigo = resolveStaffCodigo(fallbackCodigo, obj);
        return new SecretariaSession(
                codigo,
                optStringSafe(obj, "usu_nombre"),
                optStringSafe(obj, "usu_apellido"),
                optStringSafe(obj, "usu_direccion"),
                optStringSafe(obj, "usu_celular"),
                optStringSafe(obj, "usu_correo")
        );
    }

    @NonNull
    private ValidadorSession parseValidadorSession(@NonNull String fallbackCodigo,
                                                   @NonNull JSONObject obj) {
        String codigo = resolveStaffCodigo(fallbackCodigo, obj);
        return new ValidadorSession(
                codigo,
                optStringSafe(obj, "usu_nombre"),
                optStringSafe(obj, "usu_apellido"),
                optStringSafe(obj, "usu_direccion"),
                optStringSafe(obj, "usu_celular"),
                optStringSafe(obj, "usu_correo")
        );
    }

    @NonNull
    private String resolveStaffCodigo(@NonNull String fallbackCodigo, @NonNull JSONObject obj) {
        String codigo = optStringSafe(obj, "usu_codigo_dni");
        return codigo.isEmpty() ? fallbackCodigo : codigo;
    }

    @NonNull
    private static String optStringSafe(@NonNull JSONObject obj, @NonNull String key) {
        return obj.isNull(key) ? "" : obj.optString(key, "");
    }
}
