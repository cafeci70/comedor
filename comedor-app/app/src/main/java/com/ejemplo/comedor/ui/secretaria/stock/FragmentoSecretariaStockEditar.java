package com.ejemplo.comedor.ui.secretaria.stock;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaStockEditarBinding;

/**
 * Permite a secretaría editar un periodo de stock de becados seleccionado
 * utilizando argumentos Bundle, ViewBinding y ViewModel.
 */
public class FragmentoSecretariaStockEditar extends Fragment {

    private static final String ARG_ID_STOCK = "arg_id_stock";
    private static final String ARG_PERIODO = "arg_periodo";
    private static final String ARG_BECADOS = "arg_becados";

    private FragmentFragmentoSecretariaStockEditarBinding binding;
    private SecretariaStockEditarViewModel viewModel;
    @Nullable
    private String idStock;

    public FragmentoSecretariaStockEditar() {
        // Constructor público vacío requerido
    }

    /**
     * Crea una instancia con los datos del registro de stock a editar.
     */
    @NonNull
    public static FragmentoSecretariaStockEditar newInstance(@NonNull String idStock,
                                                             @NonNull String periodo,
                                                             @NonNull String becados) {
        FragmentoSecretariaStockEditar fragment = new FragmentoSecretariaStockEditar();
        Bundle args = new Bundle();
        args.putString(ARG_ID_STOCK, idStock);
        args.putString(ARG_PERIODO, periodo);
        args.putString(ARG_BECADOS, becados);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaStockEditarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaStockEditarViewModel.class);

        Bundle args = getArguments();
        if (args != null) {
            idStock = args.getString(ARG_ID_STOCK);
            if (savedInstanceState == null) {
                binding.textPeridoStock.setText(args.getString(ARG_PERIODO, ""));
                binding.textStock.setText(args.getString(ARG_BECADOS, ""));
            }
        }

        binding.btnGuardar.setOnClickListener(v -> {
            String periodo = binding.textPeridoStock.getText().toString();
            String becados = binding.textStock.getText().toString();
            viewModel.updateStock(idStock, periodo, becados);
        });

        binding.btnCancelar.setOnClickListener(v -> navegarAReporteStock());

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnGuardar.setEnabled(!loading);
                binding.btnCancelar.setEnabled(!loading);
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getNavigateBackEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                navegarAReporteStock();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void navegarAReporteStock() {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = requireActivity().getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, new FragmentoSecretariaReporteStock()).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
