package com.ejemplo.comedor.ui.secretaria.horario;

import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.TurnosConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Rutina compartida para validar, construir y mostrar únicamente las secciones de menú
 * correspondientes a los turnos habilitados por el administrador.
 */
final class MenuTurnosUiHelper {

    private static final String VALUE_UNAVAILABLE = "No disponible";

    private MenuTurnosUiHelper() {
    }

    /**
     * Comprueba si falta completar algún campo obligatorio en los turnos habilitados.
     */
    static boolean hasMissingFields(@NonNull TurnosConfig config,
                                    @Nullable String desayuno,
                                    @Nullable String almEntrada,
                                    @Nullable String almPostre,
                                    @Nullable String almuerzo,
                                    @Nullable String almBebida,
                                    @Nullable String cenEntrada,
                                    @Nullable String cenPostre,
                                    @Nullable String cena,
                                    @Nullable String cenBebida) {
        if (config.getDesayuno().isHabilitado() && isBlank(desayuno)) {
            return true;
        }
        if (config.getAlmuerzo().isHabilitado()
                && (isBlank(almEntrada) || isBlank(almPostre) || isBlank(almuerzo) || isBlank(almBebida))) {
            return true;
        }
        return config.getCena().isHabilitado()
                && (isBlank(cenEntrada) || isBlank(cenPostre) || isBlank(cena) || isBlank(cenBebida));
    }

    /**
     * Construye el elemento {@link MenuHorarioItem} sustituyendo los turnos deshabilitados
     * por {@code "No disponible"} cuando no tienen contenido previo.
     */
    @NonNull
    static MenuHorarioItem buildItem(@NonNull String menuId,
                                     @NonNull String fecha,
                                     @NonNull TurnosConfig config,
                                     @Nullable String desayuno,
                                     @Nullable String almEntrada,
                                     @Nullable String almPostre,
                                     @Nullable String almuerzo,
                                     @Nullable String almBebida,
                                     @Nullable String cenEntrada,
                                     @Nullable String cenPostre,
                                     @Nullable String cena,
                                     @Nullable String cenBebida) {
        boolean desOn = config.getDesayuno().isHabilitado();
        boolean almOn = config.getAlmuerzo().isHabilitado();
        boolean cenOn = config.getCena().isHabilitado();
        return new MenuHorarioItem(
                menuId,
                fecha,
                resolveField(desayuno, desOn),
                resolveField(almEntrada, almOn),
                resolveField(almPostre, almOn),
                resolveField(almuerzo, almOn),
                resolveField(almBebida, almOn),
                resolveField(cenEntrada, cenOn),
                resolveField(cenPostre, cenOn),
                resolveField(cena, cenOn),
                resolveField(cenBebida, cenOn)
        );
    }

    /**
     * Muestra u oculta las secciones del formulario y actualiza el banner informativo
     * cuando algún turno fue deshabilitado desde el panel administrador.
     */
    static void applyVisibility(@Nullable TurnosConfig config,
                                @NonNull View sectionDesayuno,
                                @NonNull View sectionAlmuerzo,
                                @NonNull View sectionCena,
                                @NonNull TextView avisoView) {
        if (config == null) {
            return;
        }
        boolean desOn = config.getDesayuno().isHabilitado();
        boolean almOn = config.getAlmuerzo().isHabilitado();
        boolean cenOn = config.getCena().isHabilitado();

        sectionDesayuno.setVisibility(desOn ? View.VISIBLE : View.GONE);
        sectionAlmuerzo.setVisibility(almOn ? View.VISIBLE : View.GONE);
        sectionCena.setVisibility(cenOn ? View.VISIBLE : View.GONE);

        List<String> deshabilitados = new ArrayList<>();
        if (!desOn) {
            deshabilitados.add("Desayuno");
        }
        if (!almOn) {
            deshabilitados.add("Almuerzo");
        }
        if (!cenOn) {
            deshabilitados.add("Cena");
        }

        if (deshabilitados.isEmpty()) {
            avisoView.setVisibility(View.GONE);
        } else {
            avisoView.setText("Turnos deshabilitados por el administrador: "
                    + TextUtils.join(", ", deshabilitados));
            avisoView.setVisibility(View.VISIBLE);
        }
    }

    private static boolean isBlank(@Nullable String value) {
        return value == null || value.trim().isEmpty();
    }

    @NonNull
    private static String resolveField(@Nullable String value, boolean enabled) {
        String trimmed = value != null ? value.trim() : "";
        if (enabled || !trimmed.isEmpty()) {
            return trimmed;
        }
        return VALUE_UNAVAILABLE;
    }
}
