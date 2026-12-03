package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Contenedor genérico para respuestas paginadas del backend PHP.
 *
 * @param <T> Tipo de elemento listado en la página.
 */
public final class PaginatedResult<T> {

    /**
     * Conversor de un elemento JSON de la colección {@code items}.
     *
     * @param <T> Tipo destino.
     */
    public interface ItemParser<T> {
        @NonNull
        T parse(@NonNull JSONObject item) throws JSONException;
    }

    @NonNull
    private final List<T> items;
    private final int page;
    private final int limit;
    private final int total;
    private final int totalPages;
    private final boolean hasMore;

    public PaginatedResult(@NonNull List<T> items,
                           int page,
                           int limit,
                           int total,
                           int totalPages,
                           boolean hasMore) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.page = page;
        this.limit = limit;
        this.total = total;
        this.totalPages = totalPages;
        this.hasMore = hasMore;
    }

    @NonNull
    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getLimit() {
        return limit;
    }

    public int getTotal() {
        return total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean hasMore() {
        return hasMore;
    }

    /**
     * Interpreta un JSON con formato {@code {items, page, limit, total, total_pages, has_more}}.
     */
    @NonNull
    public static <T> PaginatedResult<T> fromJson(@NonNull JSONObject obj,
                                                   @NonNull ItemParser<T> parser) throws JSONException {
        JSONArray array = obj.optJSONArray("items");
        List<T> parsed = new ArrayList<>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                parsed.add(parser.parse(array.getJSONObject(i)));
            }
        }
        int page = Math.max(1, obj.optInt("page", 1));
        int limit = Math.max(1, obj.optInt("limit", 20));
        int total = Math.max(0, obj.optInt("total", parsed.size()));
        int totalPages = Math.max(1, obj.optInt("total_pages", 1));
        boolean hasMore = obj.optBoolean("has_more", page < totalPages);
        return new PaginatedResult<>(parsed, page, limit, total, totalPages, hasMore);
    }
}
