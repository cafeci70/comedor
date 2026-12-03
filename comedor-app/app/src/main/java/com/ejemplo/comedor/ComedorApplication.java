package com.ejemplo.comedor;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;

import com.ejemplo.comedor.core.di.AppContainer;

/**
 * Clase Application de la app Comedor. Inicializa el contenedor de dependencias
 * compartido durante todo el ciclo de vida de la aplicación.
 */
public class ComedorApplication extends Application {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(this);
    }

    @NonNull
    public AppContainer getAppContainer() {
        return appContainer;
    }

    /**
     * Obtiene el {@link AppContainer} de la aplicación a partir de cualquier {@link Context}.
     */
    @NonNull
    public static AppContainer getContainer(@NonNull Context context) {
        ComedorApplication app = (ComedorApplication) context.getApplicationContext();
        return app.getAppContainer();
    }
}
