package com.ejemplo.comedor.ui.alumno.reporte;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoReporteDesayunoBinding;

/**
 * Fragmento que muestra el ticket diario de desayuno comprado con su código QR.
 */
public class FragmentoAlumnoReporteDesayuno extends BaseReporteTicketFragment {

    private FragmentFragmentoAlumnoReporteDesayunoBinding binding;

    public FragmentoAlumnoReporteDesayuno() {
        // Constructor público vacío requerido
    }

    @NonNull
    @Override
    protected TicketTipo getTicketTipo() {
        return TicketTipo.DESAYUNO;
    }

    @NonNull
    @Override
    protected View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        binding = FragmentFragmentoAlumnoReporteDesayunoBinding.inflate(inflater, container, false);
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
