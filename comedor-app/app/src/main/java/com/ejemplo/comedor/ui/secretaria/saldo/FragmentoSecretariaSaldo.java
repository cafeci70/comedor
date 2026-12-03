package com.ejemplo.comedor.ui.secretaria.saldo;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaSaldoBinding;

/**
 * Permite a secretaría recargar saldo a un alumno verificando previamente su nombre
 * y condición de beca mediante ViewBinding y ViewModel.
 */
public class FragmentoSecretariaSaldo extends Fragment {

    private FragmentFragmentoSecretariaSaldoBinding binding;
    private SecretariaSaldoViewModel viewModel;

    public FragmentoSecretariaSaldo() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaSaldoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaSaldoViewModel.class);

        binding.btnRecargar.setOnClickListener(v -> viewModel.recargarSaldo(
                binding.alumCodigo.getText().toString(),
                binding.alumSaldo.getText().toString()
        ));

        binding.alumCodigo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.onCodigoChanged(s != null ? s.toString() : null);
            }
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnRecargar.setEnabled(!loading);
            }
        });

        viewModel.getNombreState().observe(getViewLifecycleOwner(), state -> {
            if (binding == null || state == null) {
                return;
            }
            switch (state.getMode()) {
                case FOUND:
                    binding.nombreAlumno.setText(state.getNombre());
                    break;
                case NOT_FOUND:
                    binding.nombreAlumno.setText(R.string.no_existe);
                    break;
                case PLACEHOLDER:
                default:
                    binding.nombreAlumno.setText("--");
                    break;
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getNotFoundToastEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                Toast.makeText(requireContext(), R.string.no_existe, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getClearFormEvent().observe(getViewLifecycleOwner(), event -> {
            if (binding != null && event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                binding.alumCodigo.setText("");
                binding.alumSaldo.setText("");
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
