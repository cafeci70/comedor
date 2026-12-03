package com.ejemplo.comedor.ui.alumno.comprar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoComprarCenaBinding;
import com.ejemplo.comedor.ui.alumno.reporte.FragmentoAlumnoReporteCena;

/**
 * Fragmento para la compra del ticket diario de cena.
 */
public class FragmentoAlumnoComprarCena extends BaseCompraTicketFragment {

    private FragmentFragmentoAlumnoComprarCenaBinding binding;

    public FragmentoAlumnoComprarCena() {
        // Constructor público vacío requerido
    }

    @NonNull
    @Override
    protected TicketTipo getTicketTipo() {
        return TicketTipo.CENA;
    }

    @NonNull
    @Override
    protected Fragment createReportFragment() {
        return new FragmentoAlumnoReporteCena();
    }

    @NonNull
    @Override
    protected View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        binding = FragmentFragmentoAlumnoComprarCenaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @NonNull
    @Override
    protected CompraViews extractViews() {
        return new CompraViews(binding.btnComprarCena, binding.stockTicketCena);
    }

    @Override
    protected void clearBinding() {
        binding = null;
    }
}
