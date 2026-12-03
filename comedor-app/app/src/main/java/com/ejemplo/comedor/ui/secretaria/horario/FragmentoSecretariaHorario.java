package com.ejemplo.comedor.ui.secretaria.horario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaHorarioBinding;

/**
 * Permite a secretaría registrar el menú diario seleccionando una fecha
 * utilizando ViewBinding y ViewModel.
 */
public class FragmentoSecretariaHorario extends Fragment {

    private FragmentFragmentoSecretariaHorarioBinding binding;
    private SecretariaHorarioViewModel viewModel;

    public FragmentoSecretariaHorario() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaHorarioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaHorarioViewModel.class);

        binding.calendario.setOnDateChangeListener((calendarView, year, month, dayOfMonth) ->
                viewModel.onDateSelected(year, month, dayOfMonth));

        binding.btnRegistrar.setOnClickListener(v -> viewModel.registerMenu(
                binding.textDesayuno.getText().toString(),
                binding.textAlEntrada.getText().toString(),
                binding.textAlPostre.getText().toString(),
                binding.textAl.getText().toString(),
                binding.textAlBebida.getText().toString(),
                binding.textCeEntrada.getText().toString(),
                binding.textCePostre.getText().toString(),
                binding.textCe.getText().toString(),
                binding.textCeBebida.getText().toString()
        ));

        observeViewModel();
        viewModel.loadTurnosConfig();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnRegistrar.setEnabled(!loading);
            }
        });

        viewModel.getTurnosConfig().observe(getViewLifecycleOwner(), config -> {
            if (binding != null) {
                MenuTurnosUiHelper.applyVisibility(
                        config,
                        binding.sectionDesayuno,
                        binding.sectionAlmuerzo,
                        binding.sectionCena,
                        binding.textTurnosAviso
                );
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getClearFormEvent().observe(getViewLifecycleOwner(), event -> {
            if (binding != null && event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                limpiarFormulario();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void limpiarFormulario() {
        binding.textDesayuno.setText("");
        binding.textAlEntrada.setText("");
        binding.textAlPostre.setText("");
        binding.textAl.setText("");
        binding.textAlBebida.setText("");
        binding.textCeEntrada.setText("");
        binding.textCePostre.setText("");
        binding.textCe.setText("");
        binding.textCeBebida.setText("");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
