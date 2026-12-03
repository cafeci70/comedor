package com.ejemplo.comedor.data.model;

import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Modelo inmutable que representa el ticket comprado del día, su estado de uso/vencimiento
 * y su código QR generado.
 */
public final class TicketReporte {

    @NonNull
    private final String compId;
    @NonNull
    private final String compFecha;
    @NonNull
    private final String nombreAlumno;
    @NonNull
    private final String menuResumen;
    @NonNull
    private final String qrPayload;
    @NonNull
    private final String estadoTicket;
    @NonNull
    private final String validadoEn;
    @NonNull
    private final String horaInicio;
    @NonNull
    private final String horaFin;
    @Nullable
    private final Bitmap qrBitmap;

    public TicketReporte(@NonNull String compId,
                         @NonNull String compFecha,
                         @NonNull String nombreAlumno,
                         @NonNull String menuResumen,
                         @NonNull String qrPayload,
                         @NonNull String estadoTicket,
                         @NonNull String validadoEn,
                         @NonNull String horaInicio,
                         @NonNull String horaFin,
                         @Nullable Bitmap qrBitmap) {
        this.compId = compId;
        this.compFecha = compFecha;
        this.nombreAlumno = nombreAlumno;
        this.menuResumen = menuResumen;
        this.qrPayload = qrPayload;
        this.estadoTicket = estadoTicket;
        this.validadoEn = validadoEn;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.qrBitmap = qrBitmap;
    }

    @NonNull
    public TicketReporte withQrBitmap(@Nullable Bitmap bitmap) {
        return new TicketReporte(
                compId,
                compFecha,
                nombreAlumno,
                menuResumen,
                qrPayload,
                estadoTicket,
                validadoEn,
                horaInicio,
                horaFin,
                bitmap
        );
    }

    @NonNull
    public String getCompId() {
        return compId;
    }

    @NonNull
    public String getCompFecha() {
        return compFecha;
    }

    @NonNull
    public String getNombreAlumno() {
        return nombreAlumno;
    }

    @NonNull
    public String getMenuResumen() {
        return menuResumen;
    }

    @NonNull
    public String getQrPayload() {
        return qrPayload;
    }

    @NonNull
    public String getEstadoTicket() {
        return estadoTicket;
    }

    @NonNull
    public String getValidadoEn() {
        return validadoEn;
    }

    @NonNull
    public String getHoraInicio() {
        return horaInicio;
    }

    @NonNull
    public String getHoraFin() {
        return horaFin;
    }

    @Nullable
    public Bitmap getQrBitmap() {
        return qrBitmap;
    }
}
