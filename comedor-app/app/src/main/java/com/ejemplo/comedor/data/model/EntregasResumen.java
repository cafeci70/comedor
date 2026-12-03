package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

/**
 * Resumen en vivo de atención en puerta de comedor para el rol Validador
 * (vendidos, usados, pendientes y vencidos por turno).
 */
public final class EntregasResumen {

    /**
     * Métricas de entrega de un turno específico.
     */
    public static final class TurnoEntrega {

        @NonNull
        private final String nombre;
        private final boolean habilitado;
        @NonNull
        private final String horaInicio;
        @NonNull
        private final String horaFin;
        @NonNull
        private final String motivo;
        private final int vendidos;
        private final int usados;
        private final int pendientes;
        private final int vencidos;

        public TurnoEntrega(@NonNull String nombre,
                            boolean habilitado,
                            @NonNull String horaInicio,
                            @NonNull String horaFin,
                            @NonNull String motivo,
                            int vendidos,
                            int usados,
                            int pendientes,
                            int vencidos) {
            this.nombre = nombre;
            this.habilitado = habilitado;
            this.horaInicio = horaInicio;
            this.horaFin = horaFin;
            this.motivo = motivo;
            this.vendidos = vendidos;
            this.usados = usados;
            this.pendientes = pendientes;
            this.vencidos = vencidos;
        }

        @NonNull
        public String getNombre() {
            return nombre;
        }

        public boolean isHabilitado() {
            return habilitado;
        }

        @NonNull
        public String getHorarioLabel() {
            return horaInicio + " - " + horaFin;
        }

        @NonNull
        public String getMotivo() {
            return motivo;
        }

        public int getVendidos() {
            return vendidos;
        }

        public int getUsados() {
            return usados;
        }

        public int getPendientes() {
            return pendientes;
        }

        public int getVencidos() {
            return vencidos;
        }

        @NonNull
        public static TurnoEntrega fromJson(@Nullable JSONObject obj,
                                            @NonNull String defaultIni,
                                            @NonNull String defaultFin) {
            if (obj == null) {
                return new TurnoEntrega("Sin menú registrado", true, defaultIni, defaultFin, "", 0, 0, 0, 0);
            }
            return new TurnoEntrega(
                    obj.isNull("nombre") ? "Sin menú registrado" : obj.optString("nombre", "Sin menú registrado"),
                    obj.optBoolean("habilitado", true),
                    obj.isNull("hora_inicio") ? defaultIni : obj.optString("hora_inicio", defaultIni),
                    obj.isNull("hora_fin") ? defaultFin : obj.optString("hora_fin", defaultFin),
                    obj.isNull("motivo") ? "" : obj.optString("motivo", ""),
                    Math.max(0, obj.optInt("vendidos", 0)),
                    Math.max(0, obj.optInt("usados", 0)),
                    Math.max(0, obj.optInt("pendientes", 0)),
                    Math.max(0, obj.optInt("vencidos", 0))
            );
        }
    }

    @NonNull
    private final String fecha;
    @NonNull
    private final String horaActual;
    @NonNull
    private final String turnoSugerido;
    @NonNull
    private final TurnoEntrega desayuno;
    @NonNull
    private final TurnoEntrega almuerzo;
    @NonNull
    private final TurnoEntrega cena;

    public EntregasResumen(@NonNull String fecha,
                           @NonNull String horaActual,
                           @NonNull String turnoSugerido,
                           @NonNull TurnoEntrega desayuno,
                           @NonNull TurnoEntrega almuerzo,
                           @NonNull TurnoEntrega cena) {
        this.fecha = fecha;
        this.horaActual = horaActual;
        this.turnoSugerido = turnoSugerido;
        this.desayuno = desayuno;
        this.almuerzo = almuerzo;
        this.cena = cena;
    }

    @NonNull
    public String getFecha() {
        return fecha;
    }

    @NonNull
    public String getHoraActual() {
        return horaActual;
    }

    @NonNull
    public String getTurnoSugerido() {
        return turnoSugerido;
    }

    @NonNull
    public TurnoEntrega getDesayuno() {
        return desayuno;
    }

    @NonNull
    public TurnoEntrega getAlmuerzo() {
        return almuerzo;
    }

    @NonNull
    public TurnoEntrega getCena() {
        return cena;
    }

    @NonNull
    public static EntregasResumen fromJson(@NonNull JSONObject root) {
        JSONObject turnos = root.optJSONObject("turnos");
        return new EntregasResumen(
                root.optString("fecha", "--"),
                root.optString("hora_actual", "--:--"),
                root.optString("turno_sugerido", "almuerzo"),
                TurnoEntrega.fromJson(turnos != null ? turnos.optJSONObject("desayuno") : null, "07:00", "09:30"),
                TurnoEntrega.fromJson(turnos != null ? turnos.optJSONObject("almuerzo") : null, "12:00", "14:30"),
                TurnoEntrega.fromJson(turnos != null ? turnos.optJSONObject("cena") : null, "18:00", "20:30")
        );
    }
}
