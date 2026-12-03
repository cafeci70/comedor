package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Define los tipos de ticket del comedor y la configuración de sus campos y endpoints
 * tanto para la compra diaria como para el reporte con QR.
 */
public enum TicketTipo {
    DESAYUNO(
            "/comedor-api/alumno/reportes/reporte_ticket_desayuno.php",
            null,
            null,
            "menu_desayuno",
            null,
            "Desayuno",
            "comp_desayuno",
            "menu_des_contbeca",
            "menu_des_cont",
            "/comedor-api/alumno/registrar_compra_desayuno.php"
    ),
    ALMUERZO(
            "/comedor-api/alumno/reportes/reporte_ticket_almuerzo.php",
            "menu_alm_entrada",
            "menu_alm_postre",
            "menu_almuerzo",
            "menu_alm_bebida",
            "Almuerzo",
            "comp_almuerzo",
            "menu_alm_contbeca",
            "menu_alm_cont",
            "/comedor-api/alumno/registrar_compra_almuerzo.php"
    ),
    CENA(
            "/comedor-api/alumno/reportes/reporte_ticket_cena.php",
            "menu_cen_entrada",
            "menu_cen_postre",
            "menu_cena",
            "menu_cen_bebida",
            "Cena",
            "comp_cena",
            "menu_cen_contbeca",
            "menu_cen_cont",
            "/comedor-api/alumno/registrar_compra_cena.php"
    );

    private final String reporteEndpointPath;
    @Nullable
    private final String entradaField;
    @Nullable
    private final String postreField;
    private final String platoPrincipalField;
    @Nullable
    private final String bebidaField;
    private final String label;
    private final String compraCheckField;
    private final String stockBecadoField;
    private final String stockRegularField;
    private final String registrarCompraPath;

    TicketTipo(@NonNull String reporteEndpointPath,
               @Nullable String entradaField,
               @Nullable String postreField,
               @NonNull String platoPrincipalField,
               @Nullable String bebidaField,
               @NonNull String label,
               @NonNull String compraCheckField,
               @NonNull String stockBecadoField,
               @NonNull String stockRegularField,
               @NonNull String registrarCompraPath) {
        this.reporteEndpointPath = reporteEndpointPath;
        this.entradaField = entradaField;
        this.postreField = postreField;
        this.platoPrincipalField = platoPrincipalField;
        this.bebidaField = bebidaField;
        this.label = label;
        this.compraCheckField = compraCheckField;
        this.stockBecadoField = stockBecadoField;
        this.stockRegularField = stockRegularField;
        this.registrarCompraPath = registrarCompraPath;
    }

    @NonNull
    public String getReporteEndpointPath() {
        return reporteEndpointPath;
    }

    @Nullable
    public String getEntradaField() {
        return entradaField;
    }

    @Nullable
    public String getPostreField() {
        return postreField;
    }

    @NonNull
    public String getPlatoPrincipalField() {
        return platoPrincipalField;
    }

    @Nullable
    public String getBebidaField() {
        return bebidaField;
    }

    @NonNull
    public String getLabel() {
        return label;
    }

    @NonNull
    public String getCompraCheckField() {
        return compraCheckField;
    }

    @NonNull
    public String getStockBecadoField() {
        return stockBecadoField;
    }

    @NonNull
    public String getStockRegularField() {
        return stockRegularField;
    }

    @NonNull
    public String getRegistrarCompraPath() {
        return registrarCompraPath;
    }
}
