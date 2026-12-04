package com.ejemplo.comedor.ui.alumno.comprar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.R;
import com.ejemplo.comedor.data.model.AlumnoSession;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;
import com.ejemplo.comedor.data.model.TicketCompraEstado;
import com.ejemplo.comedor.data.model.TicketTipo;

/**
 * Fragmento base compartido para la compra diaria de tickets (almuerzo o cena);
 * gestiona disponibilidad de menú, verificación de stock, saldo/beca y navegación
 * al ticket generado mediante ViewBinding y ViewModel.
 */
public abstract class BaseCompraTicketFragment extends Fragment {

    /**
     * Referencias tipadas expuestas por el ViewBinding concreto de cada subclase.
     */
    protected static final class CompraViews {
        final Button btnComprar;
        final TextView tvStock;

        public CompraViews(@NonNull Button btnComprar, @NonNull TextView tvStock) {
            this.btnComprar = btnComprar;
            this.tvStock = tvStock;
        }
    }

    private CompraTicketViewModel viewModel;
    @Nullable
    private CompraViews views;

    @NonNull
    protected abstract TicketTipo getTicketTipo();

    @NonNull
    protected abstract Fragment createReportFragment();

    @NonNull
    protected abstract View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    @NonNull
    protected abstract CompraViews extractViews();

    protected abstract void clearBinding();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflateBinding(inflater, container);
        views = extractViews();
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ComedorApplication.getContainer(requireContext()).getViewModelFactory()
        ).get(CompraTicketViewModel.class);

        if (views != null) {
            views.btnComprar.setEnabled(false);
            views.btnComprar.setOnClickListener(v -> viewModel.comprar(getTicketTipo()));
        }

        observeViewModel();

        if (viewModel.getUiState().getValue() == null) {
            viewModel.init(getTicketTipo());
        }
    }

    private void observeViewModel() {
        viewModel.getUiState().observe(getViewLifecycleOwner(), this::renderState);

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getNavigateToReportEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                cargarFragmento(createReportFragment());
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void renderState(@Nullable TicketCompraEstado state) {
        if (views == null || state == null) {
            return;
        }
        switch (state.getButtonMode()) {
            case INVALID_SESSION:
                views.btnComprar.setEnabled(false);
                views.btnComprar.setText(R.string.sesion_invalida);
                break;
            case DISABLED_BY_ADMIN:
                views.tvStock.setText("--");
                views.btnComprar.setEnabled(false);
                views.btnComprar.setText(R.string.turno_deshabilitado);
                break;
            case NO_SALE:
                views.tvStock.setText("0");
                views.btnComprar.setEnabled(false);
                views.btnComprar.setText(R.string.no_hay_venta);
                break;
            case OUT_OF_STOCK:
                views.tvStock.setText(String.valueOf(state.getStockDisponible()));
                views.btnComprar.setEnabled(false);
                views.btnComprar.setText(R.string.sin_stock);
                break;
            case READY:
                views.tvStock.setText(String.valueOf(state.getStockDisponible()));
                views.btnComprar.setEnabled(true);
                AlumnoSession session = ComedorApplication.getContainer(requireContext())
                        .getSessionRepository().getAlumnoSession();
                boolean esBecado = session != null && "si".equals(session.getBeca());
                if (esBecado) {
                    views.btnComprar.setText("Obtener ticket (Beca)");
                } else if (state.getPrecioTurno() > 0) {
                    views.btnComprar.setText("Comprar (" + state.getPrecioLabel() + ")");
                } else {
                    views.btnComprar.setText(R.string.btn_comprar);
                }
                break;
            case LOADING:
            default:
                views.btnComprar.setEnabled(false);
                break;
        }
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
        views = null;
        clearBinding();
    }
}
