package com.ejemplo.comedor.ui.alumno.reglamento;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoReglamentoBinding;

/**
 * Muestra el reglamento del comedor universitario utilizando ViewBinding.
 */
public class FragmentoAlumnoReglamento extends Fragment {

    private FragmentFragmentoAlumnoReglamentoBinding binding;

    public FragmentoAlumnoReglamento() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoAlumnoReglamentoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
