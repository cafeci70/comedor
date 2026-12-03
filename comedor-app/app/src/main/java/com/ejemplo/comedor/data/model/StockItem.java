package com.ejemplo.comedor.data.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa una fila de periodo de stock de becados devuelta por reporte_stock.php.
 */
public class StockItem {
    public final String stocId;
    public final String periodo;
    public final String becados;

    public StockItem(String stocId, String periodo, String becados) {
        this.stocId = stocId;
        this.periodo = periodo;
        this.becados = becados;
    }

    /**
     * Convierte un objeto JSON individual en una instancia de {@link StockItem}.
     */
    public static StockItem fromJsonObject(JSONObject obj) throws JSONException {
        return new StockItem(
                obj.getString("stoc_id"),
                obj.getString("stoc_periodo"),
                obj.getString("stoc_becados")
        );
    }

    /**
     * Convierte un arreglo JSON de la API en una lista tipada de elementos de stock.
     */
    public static List<StockItem> fromJsonArray(JSONArray response) throws JSONException {
        List<StockItem> items = new ArrayList<>();
        if (response == null) {
            return items;
        }
        for (int i = 0; i < response.length(); i++) {
            items.add(fromJsonObject(response.getJSONObject(i)));
        }
        return items;
    }
}
