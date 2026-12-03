package com.ejemplo.comedor.core.network;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;

/**
 * Envoltorio singleton para RequestQueue de Volley que evita crear múltiples
 * colas de red e hilos por petición, conservando además las cookies de sesión.
 */
public class VolleySingleton {

    private static volatile VolleySingleton instance;
    private RequestQueue requestQueue;
    private final Context appContext;
    private final CookieManager cookieManager;

    private VolleySingleton(Context context) {
        appContext = context.getApplicationContext();
        CookieHandler current = CookieHandler.getDefault();
        if (current instanceof CookieManager) {
            cookieManager = (CookieManager) current;
        } else {
            cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER);
            CookieHandler.setDefault(cookieManager);
        }
        requestQueue = getRequestQueue();
    }

    public static VolleySingleton getInstance(Context context) {
        if (instance == null) {
            synchronized (VolleySingleton.class) {
                if (instance == null) {
                    instance = new VolleySingleton(context);
                }
            }
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(appContext);
        }
        return requestQueue;
    }

    public <T> void addToRequestQueue(Request<T> request) {
        getRequestQueue().add(request);
    }

    /**
     * Limpia todas las cookies HTTP guardadas en el CookieManager compartido de Volley.
     */
    public void clearCookies() {
        cookieManager.getCookieStore().removeAll();
    }
}
