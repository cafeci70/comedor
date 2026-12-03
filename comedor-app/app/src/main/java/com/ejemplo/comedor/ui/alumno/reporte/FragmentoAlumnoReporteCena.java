package com.ejemplo.comedor.ui.alumno.reporte;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoReporteCenaBinding;

/**
 * Fragmento que muestra el ticket diario de cena comprado y su código QR.
 */
public class FragmentoAlumnoReporteCena extends BaseReporteTicketFragment {

    private FragmentFragmentoAlumnoReporteCenaBinding binding;

    public FragmentoAlumnoReporteCena() {
        // Constructor público vacío requerido
    }

    @NonNull
    @Override
    protected TicketTipo getTicketTipo() {
        return TicketTipo.CENA;
    }

    @NonNull
    @Override
    protected View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        binding = FragmentFragmentoAlumnoReporteCenaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @NonNull
    @Override
    protected TicketViews extractViews() {
        return new TicketViews(
                binding.rNumeroTicket,
                binding.rNombreAlumno,
                binding.rFechaTicket,
                binding.rMenu,
                binding.rEstadoTicket,
                binding.imgQr
        );
    }

    @Override
    protected void clearBinding() {
        binding = null;
    }
}
