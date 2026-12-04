package com.ejemplo.comedor.ui.secretaria.shell;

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
import com.ejemplo.comedor.databinding.ActivityMenuSecretariaBinding;
import com.ejemplo.comedor.databinding.NavHeaderMenuSecretariaBinding;
import com.ejemplo.comedor.ui.common.FragmentoCambiarClave;
import com.ejemplo.comedor.ui.common.FragmentoHorario;
import com.ejemplo.comedor.ui.secretaria.horario.FragmentoSecretariaHorario;
import com.ejemplo.comedor.ui.secretaria.horario.FragmentoSecretariaReporteHorario;
import com.ejemplo.comedor.ui.secretaria.inicio.FragmentoSecretariaInicio;
import com.ejemplo.comedor.ui.secretaria.perfil.FragmentoSecretariaPerfil;
import com.ejemplo.comedor.ui.secretaria.saldo.FragmentoSecretariaReporteAlumno;
import com.ejemplo.comedor.ui.secretaria.saldo.FragmentoSecretariaSaldo;
import com.ejemplo.comedor.ui.secretaria.stock.FragmentoSecretariaReporteStock;
import com.ejemplo.comedor.ui.secretaria.ticket.FragmentoSecretariaTicket;
import com.google.android.material.navigation.NavigationView;

/**
 * Actividad contenedora principal del módulo de Secretaría con menú lateral,
 * ViewBinding y validación/cierre de sesión gestionados por {@link MenuSecretariaViewModel}.
 */
public class MenuSecretaria extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityMenuSecretariaBinding binding;
    private NavHeaderMenuSecretariaBinding headerBinding;
    private MenuSecretariaViewModel viewModel;
    private int contador = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(this).getViewModelFactory()
        ).get(MenuSecretariaViewModel.class);

        binding = ActivityMenuSecretariaBinding.inflate(getLayoutInflater());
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
            headerBinding = NavHeaderMenuSecretariaBinding.bind(headerView);
        }

        observeViewModel();
        viewModel.verifySession();

        if (savedInstanceState == null && !isFinishing()) {
            cargarFragmento(new FragmentoSecretariaInicio());
            binding.navView.getMenu().getItem(0).setChecked(true);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else if (contador == 0) {
                    Toast.makeText(MenuSecretaria.this, "Presione nuevamente para salir", Toast.LENGTH_SHORT).show();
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
                headerBinding.textCorreoSecretaria.setText(correo);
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

        if (id == R.id.nav_home) {
            cargarFragmento(new FragmentoSecretariaInicio());
        } else if (id == R.id.nav_gallery) {
            cargarFragmento(new FragmentoSecretariaPerfil());
        } else if (id == R.id.nav_slideshow) {
            cargarFragmento(new FragmentoSecretariaSaldo());
        } else if (id == R.id.nav_tools) {
            cargarFragmento(new FragmentoSecretariaHorario());
        } else if (id == R.id.nav_ticket) {
            cargarFragmento(new FragmentoSecretariaTicket());
        } else if (id == R.id.report_alumno) {
            cargarFragmento(new FragmentoSecretariaReporteAlumno());
        } else if (id == R.id.report_stock) {
            cargarFragmento(new FragmentoSecretariaReporteStock());
        } else if (id == R.id.report_horario) {
            cargarFragmento(new FragmentoSecretariaReporteHorario());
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
