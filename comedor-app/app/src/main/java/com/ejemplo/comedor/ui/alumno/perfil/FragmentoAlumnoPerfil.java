package com.ejemplo.comedor.ui.alumno.perfil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoPerfilBinding;

/**
 * Muestra los datos de perfil del alumno autenticado utilizando ViewBinding y ViewModel.
 */
public class FragmentoAlumnoPerfil extends Fragment {

    private FragmentFragmentoAlumnoPerfilBinding binding;
    private AlumnoPerfilViewModel viewModel;

    public FragmentoAlumnoPerfil() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoAlumnoPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(AlumnoPerfilViewModel.class);

        viewModel.getPerfilState().observe(getViewLifecycleOwner(), this::renderPerfil);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadPerfil();
        }
    }

    private void renderPerfil(@Nullable AlumnoSession session) {
        if (binding == null || session == null) {
            return;
        }
        // En el XML las etiquetas llevan sufijo "_" (ej. a_nombre_), por eso ViewBinding
        // genera el sufijo "1" en los TextView de valor (ej. aNombre1 para @+id/a_nombre).
        if (session.getNombre() != null) {
            binding.aNombre1.setText(session.getNombre());
        }
        if (session.getApellidoPaterno() != null) {
            binding.aApellidoP1.setText(session.getApellidoPaterno());
        }
        if (session.getApellidoMaterno() != null) {
            binding.aApellidoM1.setText(session.getApellidoMaterno());
        }
        if (session.getCorreo() != null) {
            binding.aCorreo1.setText(session.getCorreo());
        }
        if (session.getCelular() != null) {
            binding.aCelular1.setText(session.getCelular());
        }
        if (session.getSaldo() != null) {
            binding.aSaldo1.setText(NumberUtils.formatMoney(session.getSaldo()));
        }
        if (session.getBeca() != null) {
            binding.aBeca1.setText(session.getBeca());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
