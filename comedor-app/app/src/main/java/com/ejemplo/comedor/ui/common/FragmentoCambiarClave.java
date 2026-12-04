package com.ejemplo.comedor.ui.common;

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
import com.ejemplo.comedor.databinding.FragmentFragmentoCambiarClaveBinding;

/**
 * Fragmento reutilizable para que el usuario autenticado cambie su propia contraseña.
 */
public class FragmentoCambiarClave extends Fragment {

    private FragmentFragmentoCambiarClaveBinding binding;
    private CambiarClaveViewModel viewModel;

    public FragmentoCambiarClave() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoCambiarClaveBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(CambiarClaveViewModel.class);

        binding.btnGuardarClave.setOnClickListener(v -> viewModel.cambiarClave(
                binding.inputClaveActual.getText().toString(),
                binding.inputClaveNueva.getText().toString(),
                binding.inputClaveConfirmar.getText().toString()
        ));

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnGuardarClave.setEnabled(!loading);
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String msg = event != null ? event.getContentIfNotHandled() : null;
            if (msg != null && isAdded()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getClearFieldsEvent().observe(getViewLifecycleOwner(), event -> {
            if (binding != null && event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                binding.inputClaveActual.setText("");
                binding.inputClaveNueva.setText("");
                binding.inputClaveConfirmar.setText("");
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
