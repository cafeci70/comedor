package com.ejemplo.comedor.ui.secretaria.horario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.ui.common.PaginationUiHelper;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaReporteHorarioBinding;
import com.ejemplo.comedor.ui.common.MenuHorarioAdapter;

/**
 * Muestra la tabla de menús para Secretaría con acciones de edición y eliminación confirmada,
 * utilizando ViewBinding y ViewModel.
 */
public class FragmentoSecretariaReporteHorario extends Fragment {

    private FragmentFragmentoSecretariaReporteHorarioBinding binding;
    private SecretariaReporteHorarioViewModel viewModel;

    public FragmentoSecretariaReporteHorario() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaReporteHorarioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaReporteHorarioViewModel.class);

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
                binding.listaMenus.setAdapter(new MenuHorarioAdapter(
                        requireContext(),
                        pageData.getItems(),
                        new MenuHorarioAdapter.OnMenuActionListener() {
                            @Override
                            public void onEdit(MenuHorarioItem item) {
                                abrirEdicionMenu(item);
                            }

                            @Override
                            public void onDelete(MenuHorarioItem item) {
                                confirmarEliminarMenu(item);
                            }
                        }
                ));
                PaginationUiHelper.bind(binding.paginationBar, pageData, viewModel::loadMenuHorarioPage);
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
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

    private void abrirEdicionMenu(@NonNull MenuHorarioItem item) {
        cargarFragmento(FragmentoSecretariaHorarioEditar.newInstance(item));
    }

    private void confirmarEliminarMenu(@NonNull MenuHorarioItem item) {
        if (!isAdded()) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Deseas eliminar el menú del " + item.fecha + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> viewModel.deleteMenu(item.menuId))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cargarFragmento(@NonNull Fragment fragment) {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = requireActivity().getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, fragment).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
