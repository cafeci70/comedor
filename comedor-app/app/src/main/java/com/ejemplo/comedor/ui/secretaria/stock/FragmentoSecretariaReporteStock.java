package com.ejemplo.comedor.ui.secretaria.stock;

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
import com.ejemplo.comedor.data.model.StockItem;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaReporteStockBinding;

/**
 * Muestra los periodos de stock de becados con acciones de edición y eliminación confirmada,
 * utilizando ViewBinding y ViewModel.
 */
public class FragmentoSecretariaReporteStock extends Fragment {

    private FragmentFragmentoSecretariaReporteStockBinding binding;
    private SecretariaReporteStockViewModel viewModel;

    public FragmentoSecretariaReporteStock() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaReporteStockBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaReporteStockViewModel.class);

        observeViewModel();

        if (viewModel.getStockState().getValue() == null) {
            viewModel.loadStockList();
        }
    }

    private void observeViewModel() {
        viewModel.getStockState().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            if (resource.isSuccess() && resource.getData() != null) {
                PaginatedResult<StockItem> pageData = resource.getData();
                binding.listaStock.setAdapter(new StockAdapter(
                        requireContext(),
                        pageData.getItems(),
                        new StockAdapter.OnStockActionListener() {
                            @Override
                            public void onEdit(StockItem item) {
                                abrirEdicionStock(item);
                            }

                            @Override
                            public void onDelete(StockItem item) {
                                confirmarEliminarStock(item);
                            }
                        }
                ));
                PaginationUiHelper.bind(binding.paginationBar, pageData, viewModel::loadStockListPage);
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

    private void abrirEdicionStock(@NonNull StockItem item) {
        cargarFragmento(FragmentoSecretariaStockEditar.newInstance(
                item.stocId,
                item.periodo,
                item.becados
        ));
    }

    private void confirmarEliminarStock(@NonNull StockItem item) {
        if (!isAdded()) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Deseas eliminar el stock del periodo " + item.periodo + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> viewModel.deleteStock(item.stocId))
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
