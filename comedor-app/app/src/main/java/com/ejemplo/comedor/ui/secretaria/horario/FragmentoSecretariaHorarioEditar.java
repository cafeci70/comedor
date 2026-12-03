package com.ejemplo.comedor.ui.secretaria.horario;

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
import com.ejemplo.comedor.data.model.MenuHorarioItem;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaHorarioEditarBinding;

/**
 * Permite a secretaría editar un menú diario seleccionado
 * utilizando argumentos Bundle, ViewBinding y ViewModel.
 */
public class FragmentoSecretariaHorarioEditar extends Fragment {

    private static final String ARG_ID_MENU = "arg_id_menu";
    private static final String ARG_FECHA = "arg_fecha";
    private static final String ARG_DESAYUNO = "arg_desayuno";
    private static final String ARG_ALM_ENTRADA = "arg_alm_entrada";
    private static final String ARG_ALM_POSTRE = "arg_alm_postre";
    private static final String ARG_ALMUERZO = "arg_almuerzo";
    private static final String ARG_ALM_BEBIDA = "arg_alm_bebida";
    private static final String ARG_CEN_ENTRADA = "arg_cen_entrada";
    private static final String ARG_CEN_POSTRE = "arg_cen_postre";
    private static final String ARG_CENA = "arg_cena";
    private static final String ARG_CEN_BEBIDA = "arg_cen_bebida";

    private FragmentFragmentoSecretariaHorarioEditarBinding binding;
    private SecretariaHorarioEditarViewModel viewModel;
    @Nullable
    private String idMenu;

    public FragmentoSecretariaHorarioEditar() {
        // Constructor público vacío requerido
    }

    /**
     * Crea una instancia con los datos completos del menú a editar.
     */
    @NonNull
    public static FragmentoSecretariaHorarioEditar newInstance(@NonNull MenuHorarioItem item) {
        FragmentoSecretariaHorarioEditar fragment = new FragmentoSecretariaHorarioEditar();
        Bundle args = new Bundle();
        args.putString(ARG_ID_MENU, item.menuId);
        args.putString(ARG_FECHA, item.fecha);
        args.putString(ARG_DESAYUNO, item.desayuno);
        args.putString(ARG_ALM_ENTRADA, item.almEntrada);
        args.putString(ARG_ALM_POSTRE, item.almPostre);
        args.putString(ARG_ALMUERZO, item.almuerzo);
        args.putString(ARG_ALM_BEBIDA, item.almBebida);
        args.putString(ARG_CEN_ENTRADA, item.cenEntrada);
        args.putString(ARG_CEN_POSTRE, item.cenPostre);
        args.putString(ARG_CENA, item.cena);
        args.putString(ARG_CEN_BEBIDA, item.cenBebida);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaHorarioEditarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaHorarioEditarViewModel.class);

        Bundle args = getArguments();
        if (args != null) {
            idMenu = args.getString(ARG_ID_MENU);
            viewModel.setInitialDate(args.getString(ARG_FECHA, ""));
            if (savedInstanceState == null) {
                binding.textDesayuno.setText(args.getString(ARG_DESAYUNO, ""));
                binding.textAlEntrada.setText(args.getString(ARG_ALM_ENTRADA, ""));
                binding.textAlPostre.setText(args.getString(ARG_ALM_POSTRE, ""));
                binding.textAl.setText(args.getString(ARG_ALMUERZO, ""));
                binding.textAlBebida.setText(args.getString(ARG_ALM_BEBIDA, ""));
                binding.textCeEntrada.setText(args.getString(ARG_CEN_ENTRADA, ""));
                binding.textCePostre.setText(args.getString(ARG_CEN_POSTRE, ""));
                binding.textCe.setText(args.getString(ARG_CENA, ""));
                binding.textCeBebida.setText(args.getString(ARG_CEN_BEBIDA, ""));
            }
        }

        binding.calendario.setOnDateChangeListener((calendarView, year, month, dayOfMonth) ->
                viewModel.onDateSelected(year, month, dayOfMonth));

        binding.btnRegistrar.setOnClickListener(v -> viewModel.updateMenu(
                idMenu,
                binding.textDesayuno.getText().toString(),
                binding.textAlEntrada.getText().toString(),
                binding.textAlPostre.getText().toString(),
                binding.textAl.getText().toString(),
                binding.textAlBebida.getText().toString(),
                binding.textCeEntrada.getText().toString(),
                binding.textCePostre.getText().toString(),
                binding.textCe.getText().toString(),
                binding.textCeBebida.getText().toString()
        ));

        binding.btnCancelar.setOnClickListener(v -> navegarAReporteHorario());

        observeViewModel();
        viewModel.loadTurnosConfig();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding != null && loading != null) {
                binding.btnRegistrar.setEnabled(!loading);
                binding.btnCancelar.setEnabled(!loading);
            }
        });

        viewModel.getTurnosConfig().observe(getViewLifecycleOwner(), config -> {
            if (binding != null) {
                MenuTurnosUiHelper.applyVisibility(
                        config,
                        binding.sectionDesayuno,
                        binding.sectionAlmuerzo,
                        binding.sectionCena,
                        binding.textTurnosAviso
                );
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
                navegarAReporteHorario();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void navegarAReporteHorario() {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = requireActivity().getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, new FragmentoSecretariaReporteHorario()).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
