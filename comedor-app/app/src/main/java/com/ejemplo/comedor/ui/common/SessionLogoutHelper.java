package com.ejemplo.comedor.ui.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.ui.login.MainActivity;

/**
 * Rutina compartida para manejar la expiración de sesión (HTTP 401) desde cualquier pantalla.
 */
public final class SessionLogoutHelper {

    private SessionLogoutHelper() {
    }

    /**
     * Limpia el estado local de sesión y redirige a {@link MainActivity} cuando el servidor
     * rechaza una petición con HTTP 401 (sesión expirada o inexistente).
     */
    public static void handleSessionExpired(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        Context appContext = activity.getApplicationContext();
        ComedorApplication.getContainer(appContext).getAuthRepository().logout();

        Toast.makeText(appContext, "Sesión expirada. Inicia sesión nuevamente.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
