package com.ejemplo.comedor.ui.validador.shell;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.databinding.ActivityMenuValidadorBinding;
import com.ejemplo.comedor.databinding.NavHeaderMenuValidadorBinding;
import com.ejemplo.comedor.ui.common.FragmentoCambiarClave;
import com.ejemplo.comedor.ui.common.FragmentoHorario;
import com.ejemplo.comedor.ui.login.MainActivity;
import com.ejemplo.comedor.ui.validador.escaner.FragmentoValidadorEscaner;
import com.ejemplo.comedor.ui.validador.resumen.FragmentoValidadorResumen;
import com.google.android.material.navigation.NavigationView;

/**
 * Actividad principal del rol Validador de Comedor (validación de tickets QR en puerta
 * y control en vivo de entregas).
 */
public class MenuValidador extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityMenuValidadorBinding binding;
    private NavHeaderMenuValidadorBinding headerBinding;
    private MenuValidadorViewModel viewModel;
    private int contador = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(this).getViewModelFactory()
        ).get(MenuValidadorViewModel.class);

        binding = ActivityMenuValidadorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = binding.getRoot().findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        binding.navView.setNavigationItemSelectedListener(this);

        View headerView = binding.navView.getHeaderView(0);
        if (headerView != null) {
            headerBinding = NavHeaderMenuValidadorBinding.bind(headerView);
        }

        observeViewModel();
        viewModel.verifySession();

        if (savedInstanceState == null && !isFinishing()) {
            cargarFragmento(new FragmentoValidadorEscaner());
            binding.navView.getMenu().getItem(0).setChecked(true);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else if (contador == 0) {
                    Toast.makeText(MenuValidador.this, "Presione nuevamente para salir", Toast.LENGTH_SHORT).show();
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
        viewModel.getNombreHeader().observe(this, nombre -> {
            if (headerBinding != null && nombre != null) {
                headerBinding.textNombreValidador.setText(nombre);
            }
        });

        viewModel.getCorreoHeader().observe(this, correo -> {
            if (headerBinding != null && correo != null) {
                headerBinding.textCorreoValidador.setText(correo);
            }
        });

        viewModel.getNavigateToLoginEvent().observe(this, event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_secretaria, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            viewModel.logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_validador_escaner) {
            cargarFragmento(new FragmentoValidadorEscaner());
        } else if (id == R.id.nav_validador_resumen) {
            cargarFragmento(new FragmentoValidadorResumen());
        } else if (id == R.id.nav_validador_horarios) {
            cargarFragmento(new FragmentoHorario());
        } else if (id == R.id.nav_cambiar_clave) {
            cargarFragmento(new FragmentoCambiarClave());
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void cargarFragmento(@NonNull Fragment fragment) {
        FragmentManager manager = getSupportFragmentManager();
        manager.beginTransaction().replace(R.id.contenedor_fragmento, fragment).commit();
    }
}
