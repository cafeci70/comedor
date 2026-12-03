package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Modelo inmutable del resumen diario de ventas de tickets de desayuno, almuerzo y cena
 * consumido por el módulo nativo de inicio de Secretaría.
 */
public class ResumenVentas {

    /**
     * Totales de venta y estado de habilitación para un turno específico (desayuno, almuerzo o cena).
     */
    public static class ComidaResumen {

        @NonNull
        private final String nombre;
        private final int becados;
        private final int noBecados;
        private final int total;
        private final boolean habilitado;
        @NonNull
        private final String motivo;

        public ComidaResumen(@NonNull String nombre,
                             int becados,
                             int noBecados,
                             int total,
                             boolean habilitado,
                             @Nullable String motivo) {
            this.nombre = nombre;
            this.becados = becados;
            this.noBecados = noBecados;
            this.total = total;
            this.habilitado = habilitado;
            this.motivo = motivo != null ? motivo.trim() : "";
        }

        @NonNull
        public String getNombre() {
            return nombre;
        }

        public int getBecados() {
            return becados;
        }

        public int getNoBecados() {
            return noBecados;
        }

        public int getTotal() {
            return total;
        }

        public boolean isHabilitado() {
            return habilitado;
        }

        @NonNull
        public String getMotivo() {
            return motivo;
        }

        @NonNull
        public static ComidaResumen fromJson(@NonNull JSONObject obj) {
            String nombre = obj.optString("nombre", "Sin menú registrado");
            int becados = Math.max(0, obj.optInt("becados", 0));
            int noBecados = Math.max(0, obj.optInt("nobecados", 0));
            int total = Math.max(0, obj.optInt("total", becados + noBecados));
            boolean habilitado = obj.optBoolean("habilitado", true);
            String motivo = obj.isNull("motivo") ? "" : obj.optString("motivo", "");
            return new ComidaResumen(nombre, becados, noBecados, total, habilitado, motivo);
        }
    }

    @NonNull
    private final String fecha;
    @NonNull
    private final ComidaResumen desayuno;
    @NonNull
    private final ComidaResumen almuerzo;
    @NonNull
    private final ComidaResumen cena;

    public ResumenVentas(@NonNull String fecha,
                         @NonNull ComidaResumen desayuno,
                         @NonNull ComidaResumen almuerzo,
                         @NonNull ComidaResumen cena) {
        this.fecha = fecha;
        this.desayuno = desayuno;
        this.almuerzo = almuerzo;
        this.cena = cena;
    }

    @NonNull
    public String getFecha() {
        return fecha;
    }

    @NonNull
    public ComidaResumen getDesayuno() {
        return desayuno;
    }

    @NonNull
    public ComidaResumen getAlmuerzo() {
        return almuerzo;
    }

    @NonNull
    public ComidaResumen getCena() {
        return cena;
    }

    public int getTotalGeneral() {
        return desayuno.getTotal() + almuerzo.getTotal() + cena.getTotal();
    }

    /**
     * Construye el resumen diario a partir del JSON devuelto por {@code resumen_ventas.php}.
     */
    @NonNull
    public static ResumenVentas fromJson(@NonNull JSONObject obj) throws JSONException {
        String fecha = obj.getString("fecha");
        JSONObject desObj = obj.optJSONObject("desayuno");
        JSONObject almObj = obj.optJSONObject("almuerzo");
        JSONObject cenObj = obj.optJSONObject("cena");
        ComidaResumen desayuno = desObj != null
                ? ComidaResumen.fromJson(desObj)
                : new ComidaResumen("Sin menú registrado", 0, 0, 0, true, "");
        ComidaResumen almuerzo = almObj != null
                ? ComidaResumen.fromJson(almObj)
                : new ComidaResumen("Sin menú registrado", 0, 0, 0, true, "");
        ComidaResumen cena = cenObj != null
                ? ComidaResumen.fromJson(cenObj)
                : new ComidaResumen("Sin menú registrado", 0, 0, 0, true, "");
        return new ResumenVentas(fecha, desayuno, almuerzo, cena);
    }
}
