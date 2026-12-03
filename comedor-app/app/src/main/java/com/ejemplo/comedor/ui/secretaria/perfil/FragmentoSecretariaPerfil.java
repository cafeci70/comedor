package com.ejemplo.comedor.ui.secretaria.perfil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.data.model.SecretariaSession;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaPerfilBinding;

/**
 * Muestra los datos de perfil de secretaría utilizando ViewBinding y ViewModel.
 */
public class FragmentoSecretariaPerfil extends Fragment {

    private FragmentFragmentoSecretariaPerfilBinding binding;
    private SecretariaPerfilViewModel viewModel;

    public FragmentoSecretariaPerfil() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaPerfilViewModel.class);

        viewModel.getPerfilState().observe(getViewLifecycleOwner(), this::renderPerfil);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadPerfil();
        }
    }

    private void renderPerfil(@Nullable SecretariaSession session) {
        if (binding == null || session == null) {
            return;
        }
        // En el XML las etiquetas llevan sufijo "_" (ej. s_nombre_), por eso ViewBinding
        // genera el sufijo "1" en los TextView de valor (ej. sNombre1 para @+id/s_nombre).
        if (session.getNombre() != null) {
            binding.sNombre1.setText(session.getNombre());
        }
        if (session.getApellido() != null) {
            binding.sApellido1.setText(session.getApellido());
        }
        if (session.getDireccion() != null) {
            binding.sDireccion1.setText(session.getDireccion());
        }
        if (session.getCelular() != null) {
            binding.sCelular1.setText(session.getCelular());
        }
        if (session.getCorreo() != null) {
            binding.sCorreo1.setText(session.getCorreo());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
