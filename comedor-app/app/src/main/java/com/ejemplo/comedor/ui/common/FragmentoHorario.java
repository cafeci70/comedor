package com.ejemplo.comedor.ui.common;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.databinding.FragmentFragmentoHorarioBinding;

/**
 * Muestra los horarios de atención configurados en el comedor universitario utilizando ViewBinding.
 */
public class FragmentoHorario extends Fragment {

    private FragmentFragmentoHorarioBinding binding;
    private HorarioViewModel viewModel;

    public FragmentoHorario() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoHorarioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(HorarioViewModel.class);

        viewModel.getTurnosConfig().observe(getViewLifecycleOwner(), config -> {
            if (binding != null && config != null) {
                binding.textHorariosTurnos.setText(formatearHorarios(config));
            }
        });
        viewModel.loadHorarios();
    }

    @NonNull
    private String formatearHorarios(@NonNull TurnosConfig config) {
        return formatTurno("Desayuno", config.getDesayuno()) + "\n"
                + formatTurno("Almuerzo", config.getAlmuerzo()) + "\n"
                + formatTurno("Cena", config.getCena());
    }

    @NonNull
    private String formatTurno(@NonNull String nombre, @NonNull TurnosConfig.TurnoEstado estado) {
        String precio = estado.getPrecio() > 0 ? " · Tarifa: " + estado.getPrecioLabel() : "";
        if (!estado.isHabilitado()) {
            return nombre + ": Deshabilitado (" + estado.getMotivoOrDefault() + ")" + precio;
        }
        return nombre + ": " + estado.getHorarioLabel() + precio;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
