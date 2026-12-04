package com.ejemplo.comedor.ui.secretaria.saldo;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.data.model.AlumnoResumen;
import com.ejemplo.comedor.data.model.AlumnoResumen;
import com.ejemplo.comedor.data.model.PaginatedResult;
import com.ejemplo.comedor.data.model.SaldoMovimiento;
import com.ejemplo.comedor.databinding.FragmentFragmentoSecretariaReporteAlumnoBinding;
import com.ejemplo.comedor.ui.common.PaginationUiHelper;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;

import java.util.List;

/**
 * Permite a secretaría buscar un alumno por código, consultar su saldo/beca
 * y revisar su historial paginado de movimientos de caja.
 */
public class FragmentoSecretariaReporteAlumno extends Fragment {

    private FragmentFragmentoSecretariaReporteAlumnoBinding binding;
    private SecretariaReporteAlumnoViewModel viewModel;

    public FragmentoSecretariaReporteAlumno() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoSecretariaReporteAlumnoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(SecretariaReporteAlumnoViewModel.class);

        binding.btnBuscar.setOnClickListener(v ->
                viewModel.buscarAlumno(binding.codigoAlumno.getText().toString()));

        binding.btnEditarSaldo.setOnClickListener(v -> abrirEdicionSaldo());

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getAlumnoState().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            binding.btnBuscar.setEnabled(!resource.isLoading());

            if (resource.isSuccess() && resource.getData() != null) {
                AlumnoResumen alumno = resource.getData();
                binding.textNombreAlumno.setText(alumno.getNombres());
                binding.textCodigoAlumno.setText(alumno.getCodigo());
                binding.textSaldoAlumno.setText(NumberUtils.formatMoney(alumno.getSaldo()));
                binding.textBecadoAlumno.setText(alumno.getBeca());
                binding.btnEditarSaldo.setVisibility(alumno.canEditSaldo() ? View.VISIBLE : View.INVISIBLE);
                binding.cardMovimientosSaldo.setVisibility(View.VISIBLE);
            } else if (resource.isError()) {
                binding.btnEditarSaldo.setVisibility(View.INVISIBLE);
                binding.cardMovimientosSaldo.setVisibility(View.GONE);
            }
        });

        viewModel.getMovimientosState().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            if (resource.isSuccess() && resource.getData() != null) {
                renderMovimientos(resource.getData());
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getClearSearchEvent().observe(getViewLifecycleOwner(), event -> {
            if (binding != null && event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                binding.codigoAlumno.setText("");
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void renderMovimientos(@NonNull PaginatedResult<SaldoMovimiento> pageData) {
        binding.cardMovimientosSaldo.setVisibility(View.VISIBLE);
        binding.containerMovimientosSaldo.removeAllViews();

        List<SaldoMovimiento> items = pageData.getItems();
        if (items.isEmpty()) {
            binding.textMovimientosVacio.setVisibility(View.VISIBLE);
        } else {
            binding.textMovimientosVacio.setVisibility(View.GONE);
            for (int i = 0; i < items.size(); i++) {
                SaldoMovimiento mov = items.get(i);
                TextView rowView = new TextView(requireContext());
                rowView.setText(mov.getResumenLinea());
                rowView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                rowView.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary));
                int padV = (int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());
                rowView.setPadding(0, padV, 0, padV);
                binding.containerMovimientosSaldo.addView(rowView);

                if (i < items.size() - 1) {
                    View divider = new View(requireContext());
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics())
                    );
                    divider.setLayoutParams(params);
                    divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.dividerSoft));
                    binding.containerMovimientosSaldo.addView(divider);
                }
            }
        }

        PaginationUiHelper.bind(binding.paginationMovimientos, pageData, viewModel::loadMovimientosPage);
    }

    private void abrirEdicionSaldo() {
        cargarFragmento(FragmentoSecretariaAlumnoSaldoEditar.newInstance(
                binding.textCodigoAlumno.getText().toString(),
                binding.textSaldoAlumno.getText().toString()
        ));
    }

    private void cargarFragmento(@NonNull Fragment fragment) {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = requireActivity().getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, fragment).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
