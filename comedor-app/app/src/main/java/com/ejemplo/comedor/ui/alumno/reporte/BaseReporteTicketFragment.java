package com.ejemplo.comedor.ui.alumno.reporte;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ComedorApplication;
import com.ejemplo.comedor.data.model.TicketReporte;
import com.ejemplo.comedor.data.model.TicketTipo;
import com.ejemplo.comedor.ui.common.SessionLogoutHelper;

/**
 * Fragmento base compartido para mostrar los tickets comprados del día (desayuno, almuerzo o cena)
 * junto con su estado vigente/usado/vencido y su código QR.
 */
public abstract class BaseReporteTicketFragment extends Fragment {

    /**
     * Referencias tipadas expuestas por el ViewBinding concreto de cada subclase.
     */
    protected static final class TicketViews {
        final TextView numeroTicket;
        final TextView nombreAlumno;
        final TextView fecha;
        final TextView menu;
        final TextView estadoTicket;
        final ImageView imgQr;

        public TicketViews(@NonNull TextView numeroTicket,
                           @NonNull TextView nombreAlumno,
                           @NonNull TextView fecha,
                           @NonNull TextView menu,
                           @NonNull TextView estadoTicket,
                           @NonNull ImageView imgQr) {
            this.numeroTicket = numeroTicket;
            this.nombreAlumno = nombreAlumno;
            this.fecha = fecha;
            this.menu = menu;
            this.estadoTicket = estadoTicket;
            this.imgQr = imgQr;
        }
    }

    private static final long AUTO_REFRESH_QR_MS = 45_000L;

    private final Handler qrRefreshHandler = new Handler(Looper.getMainLooper());
    private boolean ticketPendiente = false;
    private final Runnable qrRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || !ticketPendiente || viewModel == null) {
                return;
            }
            viewModel.loadTicket(getTicketTipo());
            qrRefreshHandler.postDelayed(this, AUTO_REFRESH_QR_MS);
        }
    };

    private ReporteTicketViewModel viewModel;
    @Nullable
    private TicketViews views;

    @NonNull
    protected abstract TicketTipo getTicketTipo();

    @NonNull
    protected abstract View inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    @NonNull
    protected abstract TicketViews extractViews();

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
        ).get(ReporteTicketViewModel.class);

        observeViewModel();

        if (viewModel.getTicketState().getValue() == null) {
            viewModel.loadTicket(getTicketTipo());
        }
    }

    private void observeViewModel() {
        viewModel.getTicketState().observe(getViewLifecycleOwner(), resource -> {
            if (views == null || resource == null) {
                return;
            }
            if (resource.isSuccess() && resource.getData() != null) {
                renderTicket(resource.getData());
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSessionExpiredEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && !event.hasBeenHandled() && isAdded()) {
                event.getContentIfNotHandled();
                SessionLogoutHelper.handleSessionExpired(requireActivity());
            }
        });
    }

    private void renderTicket(@NonNull TicketReporte ticket) {
        if (views == null) {
            return;
        }
        views.numeroTicket.setText(ticket.getCompId());
        views.nombreAlumno.setText(ticket.getNombreAlumno());
        views.fecha.setText(ticket.getCompFecha());
        views.menu.setText(ticket.getMenuResumen());

        String estado = ticket.getEstadoTicket();
        if ("usado".equals(estado)) {
            stopQrAutoRefresh();
            String hora = !ticket.getValidadoEn().isEmpty() ? " · Validado " + ticket.getValidadoEn() : "";
            views.estadoTicket.setText("USADO" + hora);
            views.estadoTicket.setBackgroundColor(Color.parseColor("#EDF5F3"));
            views.estadoTicket.setTextColor(Color.parseColor("#3E5B56"));
        } else if ("vencido".equals(estado)) {
            stopQrAutoRefresh();
            String fin = !ticket.getHoraFin().isEmpty() ? " · Cerró a las " + ticket.getHoraFin() : "";
            views.estadoTicket.setText("VENCIDO" + fin);
            views.estadoTicket.setBackgroundColor(Color.parseColor("#FCE8E6"));
            views.estadoTicket.setTextColor(Color.parseColor("#B00020"));
        } else {
            String rango = (!ticket.getHoraInicio().isEmpty() && !ticket.getHoraFin().isEmpty())
                    ? " · Atención " + ticket.getHoraInicio() + " - " + ticket.getHoraFin()
                    : "";
            views.estadoTicket.setText("VIGENTE" + rango + " · QR dinámico");
            views.estadoTicket.setBackgroundColor(Color.parseColor("#E6F4EA"));
            views.estadoTicket.setTextColor(Color.parseColor("#137333"));
            startQrAutoRefresh();
        }

        if (ticket.getQrBitmap() != null) {
            views.imgQr.setImageBitmap(ticket.getQrBitmap());
        }
    }

    private void startQrAutoRefresh() {
        ticketPendiente = true;
        qrRefreshHandler.removeCallbacks(qrRefreshRunnable);
        qrRefreshHandler.postDelayed(qrRefreshRunnable, AUTO_REFRESH_QR_MS);
    }

    private void stopQrAutoRefresh() {
        ticketPendiente = false;
        qrRefreshHandler.removeCallbacks(qrRefreshRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (ticketPendiente && viewModel != null) {
            viewModel.loadTicket(getTicketTipo());
            startQrAutoRefresh();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        qrRefreshHandler.removeCallbacks(qrRefreshRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopQrAutoRefresh();
        views = null;
        clearBinding();
    }
}
