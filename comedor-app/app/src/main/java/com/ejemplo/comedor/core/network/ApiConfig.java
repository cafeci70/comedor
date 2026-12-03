package com.ejemplo.comedor.core.network;

import androidx.annotation.NonNull;

import com.ejemplo.comedor.BuildConfig;

/**
 * Configuración centralizada de las rutas de la API REST.
 * Obtiene la URL base desde {@link BuildConfig#API_BASE_URL}.
 */
public class ApiConfig {

    /**
     * Devuelve la URL base configurada para el entorno de compilación actual.
     */
    @NonNull
    public String getBaseUrl() {
        return BuildConfig.API_BASE_URL;
    }

    /**
     * Construye la URL completa concatenando la ruta relativa a la URL base
     * garantizando una única barra diagonal intermedia.
     */
    @NonNull
    public String endpoint(@NonNull String path) {
        String base = getBaseUrl();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String cleanPath = path.startsWith("/") ? path : "/" + path;
        return base + cleanPath;
    }
}
