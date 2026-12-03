package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Estado inmutable de UI para la pantalla de compra de ticket diario (desayuno, almuerzo o cena).
 */
public final class TicketCompraEstado {

    public enum ButtonMode {
        LOADING,
        INVALID_SESSION,
        DISABLED_BY_ADMIN,
        NO_SALE,
        OUT_OF_STOCK,
        READY
    }

    @NonNull
    private final ButtonMode buttonMode;
    private final int stockDisponible;
    @Nullable
    private final String disabledMessage;

    private TicketCompraEstado(@NonNull ButtonMode buttonMode,
                               int stockDisponible,
                               @Nullable String disabledMessage) {
        this.buttonMode = buttonMode;
        this.stockDisponible = stockDisponible;
        this.disabledMessage = disabledMessage;
    }

    @NonNull
    public static TicketCompraEstado loading(int stockActual) {
        return new TicketCompraEstado(ButtonMode.LOADING, stockActual, null);
    }

    @NonNull
    public static TicketCompraEstado invalidSession() {
        return new TicketCompraEstado(ButtonMode.INVALID_SESSION, 0, null);
    }

    @NonNull
    public static TicketCompraEstado disabledByAdmin(@Nullable String message) {
        return new TicketCompraEstado(ButtonMode.DISABLED_BY_ADMIN, 0, message);
    }

    @NonNull
    public static TicketCompraEstado noSale() {
        return new TicketCompraEstado(ButtonMode.NO_SALE, 0, null);
    }

    @NonNull
    public static TicketCompraEstado outOfStock(int stockDisponible) {
        return new TicketCompraEstado(ButtonMode.OUT_OF_STOCK, stockDisponible, null);
    }

    @NonNull
    public static TicketCompraEstado ready(int stockDisponible) {
        return new TicketCompraEstado(ButtonMode.READY, stockDisponible, null);
    }

    @NonNull
    public ButtonMode getButtonMode() {
        return buttonMode;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    @Nullable
    public String getDisabledMessage() {
        return disabledMessage;
    }
}
