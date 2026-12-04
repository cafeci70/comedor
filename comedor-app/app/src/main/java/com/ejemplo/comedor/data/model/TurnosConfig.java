package com.ejemplo.comedor.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.core.utils.NumberUtils;

import org.json.JSONObject;

/**
 * Configuración global de disponibilidad y horarios de atención de los 3 turnos del comedor
 * (desayuno, almuerzo y cena) administrada desde el panel web.
 */
public final class TurnosConfig {

    /**
     * Estado y horario de atención de un turno individual.
     */
    public static final class TurnoEstado {

        private final boolean habilitado;
        @NonNull
        private final String horaInicio;
        @NonNull
        private final String horaFin;
        private final double precio;
        @NonNull
        private final String motivo;

        public TurnoEstado(boolean habilitado,
                           @Nullable String horaInicio,
                           @Nullable String horaFin,
                           @Nullable String motivo) {
            this(habilitado, horaInicio, horaFin, 0.0, motivo);
        }

        public TurnoEstado(boolean habilitado,
                           @Nullable String horaInicio,
                           @Nullable String horaFin,
                           double precio,
                           @Nullable String motivo) {
            this.habilitado = habilitado;
            this.horaInicio = horaInicio != null ? horaInicio.trim() : "";
            this.horaFin = horaFin != null ? horaFin.trim() : "";
            this.precio = Math.max(0.0, precio);
            this.motivo = motivo != null ? motivo.trim() : "";
        }

        public boolean isHabilitado() {
            return habilitado;
        }

        @NonNull
        public String getHoraInicio() {
            return horaInicio;
        }

        @NonNull
        public String getHoraFin() {
            return horaFin;
        }

        public double getPrecio() {
            return precio;
        }

        @NonNull
        public String getPrecioLabel() {
            return NumberUtils.formatMoney(precio);
        }

        @NonNull
        public String getHorarioLabel() {
            if (horaInicio.isEmpty() || horaFin.isEmpty()) {
                return "--:-- - --:--";
            }
            return horaInicio + " - " + horaFin;
        }

        @NonNull
        public String getMotivo() {
            return motivo;
        }

        @NonNull
        public String getMotivoOrDefault() {
            return motivo.isEmpty() ? "Turno deshabilitado por el administrador" : motivo;
        }

        @NonNull
        public static TurnoEstado fromJson(@Nullable JSONObject obj,
                                           @NonNull String defaultIni,
                                           @NonNull String defaultFin,
                                           double defaultPrecio) {
            if (obj == null) {
                return new TurnoEstado(true, defaultIni, defaultFin, defaultPrecio, "");
            }
            boolean habilitado = obj.optBoolean("habilitado", true);
            String ini = obj.isNull("hora_inicio") ? defaultIni : obj.optString("hora_inicio", defaultIni);
            String fin = obj.isNull("hora_fin") ? defaultFin : obj.optString("hora_fin", defaultFin);
            double precio = obj.isNull("precio")
                    ? defaultPrecio
                    : NumberUtils.parseDoubleOrDefault(obj.optString("precio", ""), defaultPrecio);
            String motivo = obj.isNull("motivo") ? "" : obj.optString("motivo", "");
            return new TurnoEstado(habilitado, ini, fin, precio, motivo);
        }
    }

    @NonNull
    private final TurnoEstado desayuno;
    @NonNull
    private final TurnoEstado almuerzo;
    @NonNull
    private final TurnoEstado cena;

    public TurnosConfig(@NonNull TurnoEstado desayuno,
                        @NonNull TurnoEstado almuerzo,
                        @NonNull TurnoEstado cena) {
        this.desayuno = desayuno;
        this.almuerzo = almuerzo;
        this.cena = cena;
    }

    @NonNull
    public static TurnosConfig allEnabled() {
        return new TurnosConfig(
                new TurnoEstado(true, "07:00", "09:30", 2.50, ""),
                new TurnoEstado(true, "12:00", "14:30", 5.00, ""),
                new TurnoEstado(true, "18:00", "20:30", 4.00, "")
        );
    }

    @NonNull
    public TurnoEstado getDesayuno() {
        return desayuno;
    }

    @NonNull
    public TurnoEstado getAlmuerzo() {
        return almuerzo;
    }

    @NonNull
    public TurnoEstado getCena() {
        return cena;
    }

    @NonNull
    public TurnoEstado getEstado(@NonNull TicketTipo tipo) {
        switch (tipo) {
            case DESAYUNO:
                return desayuno;
            case ALMUERZO:
                return almuerzo;
            case CENA:
            default:
                return cena;
        }
    }

    @NonNull
    public static TurnosConfig fromJson(@NonNull JSONObject root) {
        JSONObject turnos = root.optJSONObject("turnos");
        if (turnos == null) {
            turnos = root;
        }
        return new TurnosConfig(
                TurnoEstado.fromJson(turnos.optJSONObject("desayuno"), "07:00", "09:30", 2.50),
                TurnoEstado.fromJson(turnos.optJSONObject("almuerzo"), "12:00", "14:30", 5.00),
                TurnoEstado.fromJson(turnos.optJSONObject("cena"), "18:00", "20:30", 4.00)
        );
    }
}
