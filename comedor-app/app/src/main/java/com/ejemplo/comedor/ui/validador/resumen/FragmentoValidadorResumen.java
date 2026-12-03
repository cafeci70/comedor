package com.ejemplo.comedor.ui.validador.resumen;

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
import com.ejemplo.comedor.data.model.EntregasResumen;
import com.ejemplo.comedor.databinding.FragmentFragmentoValidadorResumenBinding;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;

/**
 * Pantalla de control en vivo para el Validador: muestra cuántos tickets de hoy
 * ya fueron entregados (usados), siguen pendientes o quedaron vencidos tras el cierre.
 */
public class FragmentoValidadorResumen extends Fragment {

    private FragmentFragmentoValidadorResumenBinding binding;
    private ValidadorResumenViewModel viewModel;

    public FragmentoValidadorResumen() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoValidadorResumenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(ValidadorResumenViewModel.class);

        binding.btnActualizarEntregas.setOnClickListener(v -> viewModel.loadResumen());

        observeViewModel();
        viewModel.loadResumen();
    }

    private void observeViewModel() {
        viewModel.getResumenResource().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            boolean loading = resource.getStatus() == Resource.Status.LOADING;
            binding.progressEntregas.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnActualizarEntregas.setEnabled(!loading);

            if (resource.getData() != null) {
                renderResumen(resource.getData());
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getUnauthorizedEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(getActivity());
            }
        });
    }

    private void renderResumen(@NonNull EntregasResumen resumen) {
        binding.textFechaHoraControl.setText(
                "Fecha: " + resumen.getFecha() + " · Hora servidor: " + resumen.getHoraActual()
        );
        bindTurno(
                "DESAYUNO",
                resumen.getDesayuno(),
                binding.textEntDesTitulo,
                binding.textEntDesNombre,
                binding.textEntDesContadores
        );
        bindTurno(
                "ALMUERZO",
                resumen.getAlmuerzo(),
                binding.textEntAlmTitulo,
                binding.textEntAlmNombre,
                binding.textEntAlmContadores
        );
        bindTurno(
                "CENA",
                resumen.getCena(),
                binding.textEntCenTitulo,
                binding.textEntCenNombre,
                binding.textEntCenContadores
        );
    }

    private void bindTurno(@NonNull String label,
                           @NonNull EntregasResumen.TurnoEntrega turno,
                           @NonNull TextView tituloView,
                           @NonNull TextView nombreView,
                           @NonNull TextView contadoresView) {
        String estado = turno.isHabilitado() ? turno.getHorarioLabel() : "DESHABILITADO";
        tituloView.setText(label + " · " + estado);
        nombreView.setText(turno.getNombre());
        contadoresView.setText(
                "Vendidos: " + turno.getVendidos()
                        + "  |  Usados: " + turno.getUsados()
                        + "  |  Pendientes: " + turno.getPendientes()
                        + "  |  Vencidos: " + turno.getVencidos()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
