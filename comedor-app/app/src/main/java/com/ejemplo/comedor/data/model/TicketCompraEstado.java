package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.utils.NumberUtils;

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
    private final double precioTurno;
    @Nullable
    private final String disabledMessage;

    private TicketCompraEstado(@NonNull ButtonMode buttonMode,
                               int stockDisponible,
                               double precioTurno,
                               @Nullable String disabledMessage) {
        this.buttonMode = buttonMode;
        this.stockDisponible = stockDisponible;
        this.precioTurno = Math.max(0.0, precioTurno);
        this.disabledMessage = disabledMessage;
    }

    @NonNull
    public static TicketCompraEstado loading(int stockActual) {
        return new TicketCompraEstado(ButtonMode.LOADING, stockActual, 0.0, null);
    }

    @NonNull
    public static TicketCompraEstado invalidSession() {
        return new TicketCompraEstado(ButtonMode.INVALID_SESSION, 0, 0.0, null);
    }

    @NonNull
    public static TicketCompraEstado disabledByAdmin(@Nullable String message) {
        return new TicketCompraEstado(ButtonMode.DISABLED_BY_ADMIN, 0, 0.0, message);
    }

    @NonNull
    public static TicketCompraEstado noSale() {
        return new TicketCompraEstado(ButtonMode.NO_SALE, 0, 0.0, null);
    }

    @NonNull
    public static TicketCompraEstado outOfStock(int stockDisponible) {
        return new TicketCompraEstado(ButtonMode.OUT_OF_STOCK, stockDisponible, 0.0, null);
    }

    @NonNull
    public static TicketCompraEstado ready(int stockDisponible) {
        return new TicketCompraEstado(ButtonMode.READY, stockDisponible, 0.0, null);
    }

    @NonNull
    public static TicketCompraEstado ready(int stockDisponible, double precioTurno) {
        return new TicketCompraEstado(ButtonMode.READY, stockDisponible, precioTurno, null);
    }

    @NonNull
    public ButtonMode getButtonMode() {
        return buttonMode;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public double getPrecioTurno() {
        return precioTurno;
    }

    @NonNull
    public String getPrecioLabel() {
        return NumberUtils.formatMoney(precioTurno);
    }

    @Nullable
    public String getDisabledMessage() {
        return disabledMessage;
    }
}
