package com.ejemplo.comedor.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.databinding.ActivityRecuperarClaveBinding;

/**
 * Pantalla de recuperación de contraseña usando código temporal de 6 dígitos emitido por Administración.
 */
public class RecuperarClaveActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "extra_codigo_recuperado";

    private ActivityRecuperarClaveBinding binding;
    private RecuperarClaveViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRecuperarClaveBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(this).getViewModelFactory()
        ).get(RecuperarClaveViewModel.class);

        String prefill = getIntent().getStringExtra(EXTRA_CODIGO);
        if (prefill != null && !prefill.trim().isEmpty()) {
            binding.inputCodigoRec.setText(prefill.trim());
        }

        binding.btnRestablecerClave.setOnClickListener(v -> viewModel.restablecerClave(
                binding.inputCodigoRec.getText().toString(),
                binding.inputOtpRec.getText().toString(),
                binding.inputNuevaClaveRec.getText().toString(),
                binding.inputConfirmarClaveRec.getText().toString()
        ));

        binding.btnVolverLogin.setOnClickListener(v -> finish());

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(this, loading -> {
            if (binding != null && loading != null) {
                binding.btnRestablecerClave.setEnabled(!loading);
            }
        });

        viewModel.getMessageEvent().observe(this, event -> {
            String msg = event != null ? event.getContentIfNotHandled() : null;
            if (msg != null) {
                Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getRecoverySuccessEvent().observe(this, event -> {
            String codigoRecuperado = event != null ? event.getContentIfNotHandled() : null;
            if (codigoRecuperado != null) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra(EXTRA_CODIGO, codigoRecuperado);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });
    }
}
