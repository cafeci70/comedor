package com.ejemplo.comedor.ui.alumno.comprar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoComprarDesayunoBinding;
import com.ejemplo.comedor.ui.alumno.reporte.FragmentoAlumnoReporteDesayuno;

/**
 * Fragmento para la compra del ticket diario de desayuno.
 */
public class FragmentoAlumnoComprarDesayuno extends BaseCompraTicketFragment {

    private FragmentFragmentoAlumnoComprarDesayunoBinding binding;

    public FragmentoAlumnoComprarDesayuno() {
        // Constructor público vacío requerido
    }

    @NonNull
    @Override
    protected TicketTipo getTicketTipo() {
        return TicketTipo.DESAYUNO;
    }

    @NonNull
    @Override
    protected Fragment createReportFragment() {
        return new FragmentoAlumnoReporteDesayuno();
    }

    @NonNull
    @Override
    protected View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        binding = FragmentFragmentoAlumnoComprarDesayunoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @NonNull
    @Override
    protected CompraViews extractViews() {
        return new CompraViews(binding.btnComprarDesayuno, binding.stockTicketDesayuno);
    }

    @Override
    protected void clearBinding() {
        binding = null;
    }
}
