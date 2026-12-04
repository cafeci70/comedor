package com.ejemplo.comedor.ui.alumno.shell;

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
import com.ejemplo.comedor.ui.login.MainActivity;
import com.ejemplo.comedor.databinding.ActivityMenuAlumnoBinding;
import com.ejemplo.comedor.databinding.NavHeaderMenuAlumnoBinding;
import com.ejemplo.comedor.ui.alumno.comprar.FragmentoAlumnoComprar;
import com.ejemplo.comedor.ui.alumno.comprar.FragmentoAlumnoComprarCena;
import com.ejemplo.comedor.ui.alumno.comprar.FragmentoAlumnoComprarDesayuno;
import com.ejemplo.comedor.ui.alumno.inicio.FragmentoAlumnoInicio;
import com.ejemplo.comedor.ui.alumno.menu.FragmentoAlumnoMenu;
import com.ejemplo.comedor.ui.alumno.perfil.FragmentoAlumnoPerfil;
import com.ejemplo.comedor.ui.alumno.reglamento.FragmentoAlumnoReglamento;
import com.ejemplo.comedor.ui.common.FragmentoCambiarClave;
import com.ejemplo.comedor.ui.common.FragmentoHorario;
import com.google.android.material.navigation.NavigationView;

/**
 * Actividad contenedora principal del módulo de Alumno con menú lateral,
 * ViewBinding y validación/sondeo de saldo delegados a {@link MenuAlumnoViewModel}.
 */
public class MenuAlumno extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityMenuAlumnoBinding binding;
    private NavHeaderMenuAlumnoBinding headerBinding;
    private MenuAlumnoViewModel viewModel;
    private int contador = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(this).getViewModelFactory()
        ).get(MenuAlumnoViewModel.class);

        binding = ActivityMenuAlumnoBinding.inflate(getLayoutInflater());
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
            headerBinding = NavHeaderMenuAlumnoBinding.bind(headerView);
        }

        observeViewModel();
        viewModel.verifySession();

        if (savedInstanceState == null && !isFinishing()) {
            cargarFragmento(new FragmentoAlumnoInicio());
            binding.navView.getMenu().getItem(0).setChecked(true);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else if (contador == 0) {
                    Toast.makeText(MenuAlumno.this, "Presione nuevamente para salir", Toast.LENGTH_SHORT).show();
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
        viewModel.getCorreoHeader().observe(this, correo -> {
            if (headerBinding != null && correo != null) {
                headerBinding.textCorreoAlumno.setText(correo);
            }
        });

        viewModel.getSaldoMessageEvent().observe(this, event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null) {
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getSessionExpiredEvent().observe(this, event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                Toast.makeText(
                        getApplicationContext(),
                        "Sesión expirada. Inicia sesión nuevamente.",
                        Toast.LENGTH_LONG
                ).show();
                irALogin(true);
            }
        });

        viewModel.getNavigateToLoginEvent().observe(this, event -> {
            if (event != null && !event.hasBeenHandled()) {
                event.getContentIfNotHandled();
                irALogin(false);
            }
        });
    }

    private void irALogin(boolean clearTask) {
        if (isFinishing()) {
            return;
        }
        Intent intent = new Intent(this, MainActivity.class);
        if (clearTask) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.startSaldoPolling();
    }

    @Override
    protected void onPause() {
        super.onPause();
        viewModel.stopSaldoPolling();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_alumno, menu);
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

        if (id == R.id.nav_home) {
            cargarFragmento(new FragmentoAlumnoInicio());
        } else if (id == R.id.nav_gallery) {
            cargarFragmento(new FragmentoAlumnoPerfil());
        } else if (id == R.id.nav_slideshow) {
            cargarFragmento(new FragmentoAlumnoMenu());
        } else if (id == R.id.nav_comprar_desayuno) {
            cargarFragmento(new FragmentoAlumnoComprarDesayuno());
        } else if (id == R.id.nav_tools) {
            cargarFragmento(new FragmentoAlumnoComprar());
        } else if (id == R.id.nav_tools2) {
            cargarFragmento(new FragmentoAlumnoComprarCena());
        } else if (id == R.id.nav_share) {
            cargarFragmento(new FragmentoAlumnoReglamento());
        } else if (id == R.id.nav_send) {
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
