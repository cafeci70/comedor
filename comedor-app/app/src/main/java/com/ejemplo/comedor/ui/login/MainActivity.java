package com.ejemplo.comedor.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.data.repository.AuthRepository;
import com.ejemplo.comedor.databinding.ActivityMainBinding;
import com.ejemplo.comedor.ui.alumno.shell.MenuAlumno;
import com.ejemplo.comedor.ui.secretaria.shell.MenuSecretaria;
import com.ejemplo.comedor.ui.validador.shell.MenuValidador;

/**
 * Pantalla de inicio de sesión para alumnos y personal de secretaría,
 * utilizando ViewBinding y {@link LoginViewModel}.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private LoginViewModel viewModel;
    private int contador = 0;

    private final ActivityResultLauncher<Intent> recuperarClaveLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && binding != null) {
                    String codigo = result.getData().getStringExtra(RecuperarClaveActivity.EXTRA_CODIGO);
                    if (codigo != null && !codigo.isEmpty()) {
                        binding.textCodigo.setText(codigo);
                        binding.textClave.setText("");
                        binding.textClave.requestFocus();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(this).getViewModelFactory()
        ).get(LoginViewModel.class);

        binding.btnIngresar.setOnClickListener(v -> viewModel.login(
                binding.textCodigo.getText().toString(),
                binding.textClave.getText().toString()
        ));

        binding.btnOlvidasteClave.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RecuperarClaveActivity.class);
            intent.putExtra(RecuperarClaveActivity.EXTRA_CODIGO, binding.textCodigo.getText().toString().trim());
            recuperarClaveLauncher.launch(intent);
        });

        observeViewModel();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (contador == 0) {
                    Toast.makeText(MainActivity.this, "Presione nuevamente para salir", Toast.LENGTH_SHORT).show();
                    contador++;
                    new CountDownTimer(3000, 1000) {
                        @Override
                        public void onTick(long millisUntilFinished) {
                        }

                        @Override
                        public void onFinish() {
                            contador = 0;
                        }
                    }.start();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(this, loading -> {
            if (binding != null && loading != null) {
                binding.btnIngresar.setEnabled(!loading);
            }
        });

        viewModel.getMessageEvent().observe(this, event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null) {
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getLoginSuccessEvent().observe(this, event -> {
            AuthRepository.LoginRole role = event != null ? event.getContentIfNotHandled() : null;
            if (role == null) {
                return;
            }
            Class<?> target;
            if (role == AuthRepository.LoginRole.ALUMNO) {
                target = MenuAlumno.class;
            } else if (role == AuthRepository.LoginRole.VALIDADOR) {
                target = MenuValidador.class;
            } else {
                target = MenuSecretaria.class;
            }
            startActivity(new Intent(getApplicationContext(), target));
            finish();
        });
    }
}
