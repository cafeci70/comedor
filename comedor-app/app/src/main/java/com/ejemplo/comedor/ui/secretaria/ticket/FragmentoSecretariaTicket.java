package com.ejemplo.comedor.ui.secretaria.ticket;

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
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaTicketBinding;

/**
 * Permite a secretaría registrar el stock de tickets de becados para un periodo
 * utilizando ViewBinding y ViewModel.
 */
public class FragmentoSecretariaTicket extends Fragment {

    private FragmentFragmentoSecretariaTicketBinding binding;
    private SecretariaTicketViewModel viewModel;

    public FragmentoSecretariaTicket() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaTicketBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaTicketViewModel.class);

        binding.btnGuardar.setOnClickListener(v -> {
            String periodo = binding.textPeridoStock.getText().toString();
            String becados = binding.textStock.getText().toString();
            viewModel.registerStock(periodo, becados);
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnGuardar.setEnabled(!loading);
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
                binding.textPeridoStock.setText("");
                binding.textStock.setText("");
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
