package com.ejemplo.comedor.ui.alumno.comprar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoComprarBinding;
import com.ejemplo.comedor.ui.alumno.reporte.FragmentoAlumnoReporteAlmuerzo;

/**
 * Fragmento para la compra del ticket diario de almuerzo.
 */
public class FragmentoAlumnoComprar extends BaseCompraTicketFragment {

    private FragmentFragmentoAlumnoComprarBinding binding;

    public FragmentoAlumnoComprar() {
        // Constructor público vacío requerido
    }

    @NonNull
    @Override
    protected TicketTipo getTicketTipo() {
        return TicketTipo.ALMUERZO;
    }

    @NonNull
    @Override
    protected Fragment createReportFragment() {
        return new FragmentoAlumnoReporteAlmuerzo();
    }

    @NonNull
    @Override
    protected View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        binding = FragmentFragmentoAlumnoComprarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @NonNull
    @Override
    protected CompraViews extractViews() {
        return new CompraViews(binding.btnComprarAlmuerzo, binding.stockTicketAlmuerzo);
    }

    @Override
    protected void clearBinding() {
        binding = null;
    }
}
