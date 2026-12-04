package com.ejemplo.comedor.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.core.common.ResultCallback;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.local.SessionManager;
import com.ejemplo.comedor.data.remote.AuthRemoteDataSource;

/**
 * Repositorio de autenticación encargado de coordinar el inicio y cierre de sesión.
 */
public class AuthRepository {

    /**
     * Roles operativos soportados tras una autenticación exitosa en la aplicación.
     */
    public enum LoginRole {
        ALUMNO,
        SECRETARIA,
        VALIDADOR
    }

    private final AuthRemoteDataSource remoteDataSource;
    private final SessionManager sessionManager;
    private final VolleyClient volleyClient;

    public AuthRepository(@NonNull AuthRemoteDataSource remoteDataSource,
                          @NonNull SessionManager sessionManager,
                          @NonNull VolleyClient volleyClient) {
        this.remoteDataSource = remoteDataSource;
        this.sessionManager = sessionManager;
        this.volleyClient = volleyClient;
    }

    /**
     * Limpia el estado previo y autentica al usuario mediante el endpoint unificado;
     * el servidor resuelve si corresponde a Alumno, Secretaría o Validador de Comedor.
     */
    public void login(@NonNull String codigo,
                      @NonNull String clave,
                      @Nullable Object tag,
                      @NonNull ResultCallback<LoginRole> callback) {
        sessionManager.clearSession();
        volleyClient.clearCookies();

        remoteDataSource.login(codigo, clave, tag, result -> {
            AuthRemoteDataSource.LoginResult data = result.getData();
            if (!result.isSuccess() || data == null) {
                sessionManager.clearSession();
                callback.onResult(Resource.error(result.getMessage()));
                return;
            }

            if (data.getRole() == LoginRole.ALUMNO && data.getAlumnoSession() != null) {
                sessionManager.setAlumnoSession(data.getAlumnoSession());
                callback.onResult(Resource.success(LoginRole.ALUMNO));
            } else if (data.getRole() == LoginRole.SECRETARIA && data.getSecretariaSession() != null) {
                sessionManager.setSecretariaSession(data.getSecretariaSession());
                callback.onResult(Resource.success(LoginRole.SECRETARIA));
            } else if (data.getRole() == LoginRole.VALIDADOR && data.getValidadorSession() != null) {
                sessionManager.setValidadorSession(data.getValidadorSession());
                callback.onResult(Resource.success(LoginRole.VALIDADOR));
            } else {
                sessionManager.clearSession();
                callback.onResult(Resource.error("Datos de sesión incompletos"));
            }
        });
    }

    /**
     * Invalida la sesión en el servidor y limpia el estado y cookies locales de Volley.
     */
    public void logout() {
        sessionManager.clearSession();
        volleyClient.clearCookies();
        remoteDataSource.logout(() -> {
            // Las cookies se limpian nuevamente al completar la respuesta remota.
        });
    }

    /**
     * Cambia la contraseña del usuario actualmente autenticado.
     */
    public void cambiarClave(@NonNull String claveActual,
                             @NonNull String claveNueva,
                             @NonNull String claveConfirmar,
                             @Nullable Object tag,
                             @NonNull ResultCallback<String> callback) {
        remoteDataSource.cambiarClave(claveActual, claveNueva, claveConfirmar, tag, callback);
    }

    /**
     * Restablece la contraseña olvidada validando un código temporal generado por el Administrador.
     */
    public void confirmarRecuperacion(@NonNull String codigo,
                                      @NonNull String otp,
                                      @NonNull String claveNueva,
                                      @NonNull String claveConfirmar,
                                      @Nullable Object tag,
                                      @NonNull ResultCallback<String> callback) {
        remoteDataSource.confirmarRecuperacion(codigo, otp, claveNueva, claveConfirmar, tag, callback);
    }

    /**
     * Cancela las peticiones pendientes asociadas a la etiqueta indicada.
     */
    public void cancelRequests(@NonNull Object tag) {
        remoteDataSource.cancelRequests(tag);
    }
}
