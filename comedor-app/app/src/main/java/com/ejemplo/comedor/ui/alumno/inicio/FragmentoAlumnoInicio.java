package com.ejemplo.comedor.ui.alumno.inicio;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.MediaController;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ejemplo.comedor.databinding.FragmentFragmentoAlumnoInicioBinding;

/**
 * Fragmento de inicio del alumno.
 *
 * El video es opcional: si se coloca un archivo en res/raw/introduccion.mp4,
 * se reproduce automáticamente. Si no existe, la pantalla funciona sin video.
 */
public class FragmentoAlumnoInicio extends Fragment {

    private FragmentFragmentoAlumnoInicioBinding binding;

    public FragmentoAlumnoInicio() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoAlumnoInicioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("DiscouragedApi")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.vFlipper.setInAnimation(requireContext(), android.R.anim.slide_in_left);
        binding.vFlipper.setOutAnimation(requireContext(), android.R.anim.slide_out_right);
        binding.vFlipper.setAutoStart(true);
        binding.vFlipper.setFlipInterval(4000);
        binding.vFlipper.startFlipping();

        String packageName = requireContext().getPackageName();
        int videoId = getResources().getIdentifier("introduccion", "raw", packageName);
        if (videoId != 0) {
            String videoPath = "android.resource://" + packageName + "/" + videoId;
            binding.videoView.setVideoURI(Uri.parse(videoPath));

            MediaController mediaController = new MediaController(requireContext());
            binding.videoView.setMediaController(mediaController);
            mediaController.setAnchorView(binding.videoView);
        } else {
            // No hay video incluido: se oculta para no dejar un recuadro vacío.
            binding.videoView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.vFlipper.stopFlipping();
            binding.videoView.stopPlayback();
            binding = null;
        }
        super.onDestroyView();
    }
}
