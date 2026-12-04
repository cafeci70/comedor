package com.ejemplo.comedor.ui.validador.escaner;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.core.common.Resource;
import com.ejemplo.comedor.data.model.TurnosConfig;
import com.ejemplo.comedor.data.model.ValidacionQrResult;
import com.ejemplo.comedor.databinding.FragmentFragmentoValidadorEscanerBinding;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

/**
 * Pantalla operativa en puerta para el rol Validador: permite escanear el QR del alumno
 * (o ingresar su código manualmente) y marcar el ticket como utilizado dentro del horario vigente.
 */
public class FragmentoValidadorEscaner extends Fragment {

    private FragmentFragmentoValidadorEscanerBinding binding;
    private ValidadorEscanerViewModel viewModel;

    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result != null && result.getContents() != null) {
                    viewModel.validarQrEscaneado(result.getContents());
                }
            });

    public FragmentoValidadorEscaner() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFragmentoValidadorEscanerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(ValidadorEscanerViewModel.class);

        binding.radioTurnos.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_desayuno) {
                viewModel.seleccionarTurno("desayuno");
            } else if (checkedId == R.id.rb_cena) {
                viewModel.seleccionarTurno("cena");
            } else {
                viewModel.seleccionarTurno("almuerzo");
            }
        });

        binding.btnEscanearQr.setOnClickListener(v -> abrirCamaraQr());
        binding.btnValidarManual.setOnClickListener(v ->
                viewModel.validarManual(binding.inputCodigoManual.getText().toString()));

        observeViewModel();
        viewModel.initTurnos();
    }

    private void abrirCamaraQr() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Apunta la cámara al QR del ticket");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        qrLauncher.launch(options);
    }

    private void observeViewModel() {
        viewModel.getTurnoSeleccionado().observe(getViewLifecycleOwner(), turno -> {
            if (binding == null || turno == null) {
                return;
            }
            if ("desayuno".equals(turno) && binding.radioTurnos.getCheckedRadioButtonId() != R.id.rb_desayuno) {
                binding.radioTurnos.check(R.id.rb_desayuno);
            } else if ("almuerzo".equals(turno) && binding.radioTurnos.getCheckedRadioButtonId() != R.id.rb_almuerzo) {
                binding.radioTurnos.check(R.id.rb_almuerzo);
            } else if ("cena".equals(turno) && binding.radioTurnos.getCheckedRadioButtonId() != R.id.rb_cena) {
                binding.radioTurnos.check(R.id.rb_cena);
            }
            actualizarTextoHorario();
        });

        viewModel.getTurnosConfig().observe(getViewLifecycleOwner(), config -> {
            if (binding != null) {
                actualizarTextoHorario();
            }
        });

        viewModel.getValidacionResource().observe(getViewLifecycleOwner(), resource -> {
            if (binding == null || resource == null) {
                return;
            }
            boolean loading = resource.getStatus() == Resource.Status.LOADING;
            binding.progressValidar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnEscanearQr.setEnabled(!loading);
            binding.btnValidarManual.setEnabled(!loading);

            if (resource.isSuccess() && resource.getData() != null) {
                renderResultado(resource.getData());
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getUnauthorizedEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(getActivity());
            }
        });
    }

    private void actualizarTextoHorario() {
        TurnosConfig.TurnoEstado estado = viewModel.getEstadoTurnoActual();
        if (!estado.isHabilitado()) {
            binding.textHorarioTurno.setText("Turno deshabilitado · " + estado.getMotivoOrDefault());
        } else {
            binding.textHorarioTurno.setText("Horario de atención: " + estado.getHorarioLabel());
        }
    }

    private void renderResultado(@NonNull ValidacionQrResult res) {
        binding.cardResultado.setVisibility(View.VISIBLE);
        String estado = res.getCodigoEstado();

        if (res.isOk()) {
            binding.textEstadoBanner.setText("VALIDADO · ENTREGAR RACIÓN");
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#E6F4EA"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#137333"));
            binding.inputCodigoManual.setText("");
        } else if ("YA_USADO".equals(estado)) {
            binding.textEstadoBanner.setText("YA UTILIZADO · NO ENTREGAR");
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#FEF7E0"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#B06000"));
        } else if ("VENCIDO".equals(estado)) {
            binding.textEstadoBanner.setText("TICKET VENCIDO · SIN REEMBOLSO");
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#FCE8E6"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#B00020"));
        } else if ("QR_EXPIRADO_CAPTURA".equals(estado)) {
            binding.textEstadoBanner.setText("QR DESACTUALIZADO · POSIBLE CAPTURA");
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#FEF7E0"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#B06000"));
        } else if ("QR_INVALIDO".equals(estado)) {
            binding.textEstadoBanner.setText("QR INVÁLIDO · VERIFICAR IDENTIDAD");
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#FCE8E6"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#B00020"));
        } else {
            binding.textEstadoBanner.setText(estado.replace('_', ' '));
            binding.textEstadoBanner.setBackgroundColor(Color.parseColor("#FCE8E6"));
            binding.textEstadoBanner.setTextColor(Color.parseColor("#B00020"));
        }

        binding.textResultadoMensaje.setText(res.getMensaje());

        if (!res.getAlumnoNombre().isEmpty()) {
            String becaLabel = "si".equalsIgnoreCase(res.getAlumnoBeca()) ? "Becado" : "Regular";
            binding.textResultadoAlumno.setText(
                    res.getAlumnoNombre() + " (" + res.getAlumnoCodigo() + ") · " + becaLabel
            );
            binding.textResultadoAlumno.setVisibility(View.VISIBLE);
        } else {
            binding.textResultadoAlumno.setVisibility(View.GONE);
        }

        StringBuilder detalle = new StringBuilder();
        if (!res.getTurnoLabel().isEmpty()) {
            detalle.append("Turno: ").append(res.getTurnoLabel());
        }
        if (!res.getHoraInicio().isEmpty() && !res.getHoraFin().isEmpty()) {
            detalle.append(" (").append(res.getHoraInicio()).append(" - ").append(res.getHoraFin()).append(")");
        }
        if (!res.getMenuNombre().isEmpty()) {
            detalle.append("\nMenú: ").append(res.getMenuNombre());
        }
        if (!res.getValidadoHora().isEmpty()) {
            detalle.append("\nHora de uso: ").append(res.getValidadoHora());
        }
        binding.textResultadoDetalle.setText(detalle.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
