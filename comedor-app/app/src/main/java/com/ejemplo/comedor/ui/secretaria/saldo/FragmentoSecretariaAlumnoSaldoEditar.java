package com.ejemplo.comedor.ui.secretaria.saldo;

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
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaAlumnoSaldoEditarBinding;

/**
 * Permite a secretaría editar el saldo de un alumno seleccionado
 * utilizando argumentos Bundle, ViewBinding y ViewModel.
 */
public class FragmentoSecretariaAlumnoSaldoEditar extends Fragment {

    private static final String ARG_ALUM_CODIGO = "arg_alum_codigo";
    private static final String ARG_ALUM_SALDO = "arg_alum_saldo";

    private FragmentFragmentoSecretariaAlumnoSaldoEditarBinding binding;
    private SecretariaAlumnoSaldoEditarViewModel viewModel;
    @Nullable
    private String alumCodigo;

    public FragmentoSecretariaAlumnoSaldoEditar() {
        // Constructor público vacío requerido
    }

    /**
     * Crea una instancia con el código y saldo actual del alumno a editar.
     */
    @NonNull
    public static FragmentoSecretariaAlumnoSaldoEditar newInstance(@NonNull String alumCodigo,
                                                                   @NonNull String saldoActual) {
        FragmentoSecretariaAlumnoSaldoEditar fragment = new FragmentoSecretariaAlumnoSaldoEditar();
        Bundle args = new Bundle();
        args.putString(ARG_ALUM_CODIGO, alumCodigo);
        args.putString(ARG_ALUM_SALDO, saldoActual);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaAlumnoSaldoEditarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaAlumnoSaldoEditarViewModel.class);

        Bundle args = getArguments();
        if (args != null) {
            alumCodigo = args.getString(ARG_ALUM_CODIGO);
            if (savedInstanceState == null) {
                binding.alumCodigo.setText(alumCodigo != null ? alumCodigo : "");
                binding.alumSaldo.setText(args.getString(ARG_ALUM_SALDO, ""));
            }
        }

        binding.btnCancelar.setOnClickListener(v -> navegarAReporteAlumno());

        binding.btnRecargar.setOnClickListener(v ->
                viewModel.updateSaldo(alumCodigo, binding.alumSaldo.getText().toString()));

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnRecargar.setEnabled(!loading);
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
                navegarAReporteAlumno();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void navegarAReporteAlumno() {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = requireActivity().getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, new FragmentoSecretariaReporteAlumno()).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
