package com.ejemplo.comedor.ui.secretaria.inicio;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.ResumenVentas;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaInicioBinding;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;

/**
 * Pantalla inicial nativa del módulo de Secretaría que muestra el resumen diario
 * de tickets vendidos (almuerzo y cena, desglosados en becados y no becados).
 */
public class FragmentoSecretariaInicio extends Fragment {

    private FragmentFragmentoSecretariaInicioBinding binding;
    private SecretariaInicioViewModel viewModel;

    public FragmentoSecretariaInicio() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaInicioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaInicioViewModel.class);

        binding.textFechaSeleccionada.setText(viewModel.getSelectedDate());
        binding.btnCambiarFecha.setOnClickListener(v -> mostrarSelectorFecha());
        binding.btnActualizar.setOnClickListener(v -> viewModel.loadResumen());

        observeViewModel();

        if (viewModel.getResumenResource().getValue() == null) {
            viewModel.loadResumen();
        }
    }

    private void observeViewModel() {
        viewModel.getResumenResource().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            boolean isLoading = resource.getStatus() == Resource.Status.LOADING;
            binding.progressResumen.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnActualizar.setEnabled(!isLoading);
            binding.btnCambiarFecha.setEnabled(!isLoading);

            ResumenVentas data = resource.getData();
            if (data != null) {
                renderResumen(data);
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && getContext() != null) {
                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getUnauthorizedEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(getActivity());
            }
        });
    }

    private void mostrarSelectorFecha() {
        if (getContext() == null) {
            return;
        }
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (picker, year, month, dayOfMonth) -> {
                    viewModel.selectDate(year, month, dayOfMonth);
                    if (binding != null) {
                        binding.textFechaSeleccionada.setText(viewModel.getSelectedDate());
                    }
                },
                viewModel.getSelectedYear(),
                viewModel.getSelectedMonthZeroBased(),
                viewModel.getSelectedDayOfMonth()
        );
        dialog.show();
    }

    private void renderResumen(@NonNull ResumenVentas resumen) {
        binding.textFechaSeleccionada.setText(resumen.getFecha());
        binding.textTotalDia.setText(String.valueOf(resumen.getTotalGeneral()));

        bindComida(
                resumen.getDesayuno(),
                binding.textDesayunoEstado,
                binding.textDesayunoNombre,
                binding.textDesayunoTotal,
                binding.textDesayunoBecados,
                binding.textDesayunoNoBecados
        );
        bindComida(
                resumen.getAlmuerzo(),
                binding.textAlmuerzoEstado,
                binding.textAlmuerzoNombre,
                binding.textAlmuerzoTotal,
                binding.textAlmuerzoBecados,
                binding.textAlmuerzoNoBecados
        );
        bindComida(
                resumen.getCena(),
                binding.textCenaEstado,
                binding.textCenaNombre,
                binding.textCenaTotal,
                binding.textCenaBecados,
                binding.textCenaNoBecados
        );
    }

    private void bindComida(@NonNull ResumenVentas.ComidaResumen comida,
                            @NonNull TextView estadoView,
                            @NonNull TextView nombreView,
                            @NonNull TextView totalView,
                            @NonNull TextView becadosView,
                            @NonNull TextView noBecadosView) {
        estadoView.setVisibility(comida.isHabilitado() ? View.GONE : View.VISIBLE);
        if (!comida.isHabilitado() && !comida.getMotivo().isEmpty()) {
            nombreView.setText(comida.getNombre() + " · " + comida.getMotivo());
        } else {
            nombreView.setText(comida.getNombre());
        }
        totalView.setText(String.valueOf(comida.getTotal()));
        becadosView.setText(String.valueOf(comida.getBecados()));
        noBecadosView.setText(String.valueOf(comida.getNoBecados()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
