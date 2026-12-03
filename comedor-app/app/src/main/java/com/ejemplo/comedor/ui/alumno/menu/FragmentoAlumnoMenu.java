package com.ejemplo.comedor.ui.alumno.menu;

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
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.ui.common.PaginationUiHelper;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoMenuBinding;
import com.ejemplo.comedor.ui.common.MenuHorarioAdapter;

/**
 * Muestra la tabla de menú semanal/diario para los alumnos utilizando ViewBinding y ViewModel.
 */
public class FragmentoAlumnoMenu extends Fragment {

    private FragmentFragmentoAlumnoMenuBinding binding;
    private AlumnoMenuViewModel viewModel;

    public FragmentoAlumnoMenu() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoAlumnoMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(AlumnoMenuViewModel.class);

        observeViewModel();

        if (viewModel.getMenuState().getValue() == null) {
            viewModel.loadMenuHorario();
        }
    }

    private void observeViewModel() {
        viewModel.getMenuState().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            if (resource.isSuccess() && resource.getData() != null) {
                PaginatedResult<MenuHorarioItem> pageData = resource.getData();
                binding.listaMenus.setAdapter(
                        new MenuHorarioAdapter(requireContext(), pageData.getItems(), null)
                );
                PaginationUiHelper.bind(binding.paginationBar, pageData, viewModel::loadMenuHorarioPage);
            }
        });

        viewModel.getErrorMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
