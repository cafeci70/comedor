package com.ejemplo.comedor.core.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.ejemplo.comedor.ui.alumno.comprar.CompraTicketViewModel;
import com.ejemplo.comedor.ui.alumno.menu.AlumnoMenuViewModel;
import com.ejemplo.comedor.ui.alumno.perfil.AlumnoPerfilViewModel;
import com.ejemplo.comedor.ui.alumno.reporte.ReporteTicketViewModel;
import com.ejemplo.comedor.ui.alumno.shell.MenuAlumnoViewModel;
import com.ejemplo.comedor.ui.common.CambiarClaveViewModel;
import com.ejemplo.comedor.ui.common.HorarioViewModel;
import com.ejemplo.comedor.ui.login.LoginViewModel;
import com.ejemplo.comedor.ui.login.RecuperarClaveViewModel;
import com.ejemplo.comedor.ui.validador.escaner.ValidadorEscanerViewModel;
import com.ejemplo.comedor.ui.validador.resumen.ValidadorResumenViewModel;
import com.ejemplo.comedor.ui.validador.shell.MenuValidadorViewModel;
import com.ejemplo.comedor.ui.secretaria.horario.SecretariaHorarioEditarViewModel;
import com.ejemplo.comedor.ui.secretaria.horario.SecretariaHorarioViewModel;
import com.ejemplo.comedor.ui.secretaria.horario.SecretariaReporteHorarioViewModel;
import com.ejemplo.comedor.ui.secretaria.inicio.SecretariaInicioViewModel;
import com.ejemplo.comedor.ui.secretaria.perfil.SecretariaPerfilViewModel;
import com.ejemplo.comedor.ui.secretaria.saldo.SecretariaAlumnoSaldoEditarViewModel;
import com.ejemplo.comedor.ui.secretaria.saldo.SecretariaReporteAlumnoViewModel;
import com.ejemplo.comedor.ui.secretaria.saldo.SecretariaSaldoViewModel;
import com.ejemplo.comedor.ui.secretaria.saldo.SecretariaSaldoViewModel;
import com.ejemplo.comedor.ui.secretaria.shell.MenuSecretariaViewModel;
import com.ejemplo.comedor.ui.secretaria.stock.SecretariaReporteStockViewModel;
import com.ejemplo.comedor.ui.secretaria.stock.SecretariaStockEditarViewModel;
import com.ejemplo.comedor.ui.secretaria.ticket.SecretariaTicketViewModel;

/**
 * Fábrica centralizada para instanciar ViewModels inyectando sus repositorios desde {@link AppContainer}.
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer appContainer;

    public ViewModelFactory(@NonNull AppContainer appContainer) {
        this.appContainer = appContainer;
    }

    @SuppressWarnings("unchecked")
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AlumnoMenuViewModel.class)) {
            return (T) new AlumnoMenuViewModel(appContainer.getMenuRepository());
        }
        if (modelClass.isAssignableFrom(AlumnoPerfilViewModel.class)) {
            return (T) new AlumnoPerfilViewModel(appContainer.getSessionRepository());
        }
        if (modelClass.isAssignableFrom(ReporteTicketViewModel.class)) {
            return (T) new ReporteTicketViewModel(appContainer.getAlumnoTicketRepository());
        }
        if (modelClass.isAssignableFrom(CompraTicketViewModel.class)) {
            return (T) new CompraTicketViewModel(appContainer.getAlumnoTicketRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaPerfilViewModel.class)) {
            return (T) new SecretariaPerfilViewModel(appContainer.getSessionRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaTicketViewModel.class)) {
            return (T) new SecretariaTicketViewModel(appContainer.getStockRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaReporteStockViewModel.class)) {
            return (T) new SecretariaReporteStockViewModel(appContainer.getStockRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaStockEditarViewModel.class)) {
            return (T) new SecretariaStockEditarViewModel(appContainer.getStockRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaHorarioViewModel.class)) {
            return (T) new SecretariaHorarioViewModel(appContainer.getMenuRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaReporteHorarioViewModel.class)) {
            return (T) new SecretariaReporteHorarioViewModel(appContainer.getMenuRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaHorarioEditarViewModel.class)) {
            return (T) new SecretariaHorarioEditarViewModel(appContainer.getMenuRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaReporteAlumnoViewModel.class)) {
            return (T) new SecretariaReporteAlumnoViewModel(appContainer.getSecretariaSaldoRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaAlumnoSaldoEditarViewModel.class)) {
            return (T) new SecretariaAlumnoSaldoEditarViewModel(appContainer.getSecretariaSaldoRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaSaldoViewModel.class)) {
            return (T) new SecretariaSaldoViewModel(appContainer.getSecretariaSaldoRepository());
        }
        if (modelClass.isAssignableFrom(SecretariaInicioViewModel.class)) {
            return (T) new SecretariaInicioViewModel(appContainer.getSecretariaReportesRepository());
        }
        if (modelClass.isAssignableFrom(MenuSecretariaViewModel.class)) {
            return (T) new MenuSecretariaViewModel(
                    appContainer.getSessionRepository(),
                    appContainer.getAuthRepository()
            );
        }
        if (modelClass.isAssignableFrom(MenuAlumnoViewModel.class)) {
            return (T) new MenuAlumnoViewModel(
                    appContainer.getSessionRepository(),
                    appContainer.getAuthRepository(),
                    appContainer.getAlumnoTicketRepository(),
                    appContainer.getAppExecutors()
            );
        }
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            return (T) new LoginViewModel(appContainer.getAuthRepository());
        }
        if (modelClass.isAssignableFrom(RecuperarClaveViewModel.class)) {
            return (T) new RecuperarClaveViewModel(appContainer.getAuthRepository());
        }
        if (modelClass.isAssignableFrom(CambiarClaveViewModel.class)) {
            return (T) new CambiarClaveViewModel(appContainer.getAuthRepository());
        }
        if (modelClass.isAssignableFrom(MenuValidadorViewModel.class)) {
            return (T) new MenuValidadorViewModel(
                    appContainer.getSessionRepository(),
                    appContainer.getAuthRepository()
            );
        }
        if (modelClass.isAssignableFrom(ValidadorEscanerViewModel.class)) {
            return (T) new ValidadorEscanerViewModel(appContainer.getValidadorRepository());
        }
        if (modelClass.isAssignableFrom(ValidadorResumenViewModel.class)) {
            return (T) new ValidadorResumenViewModel(appContainer.getValidadorRepository());
        }
        if (modelClass.isAssignableFrom(HorarioViewModel.class)) {
            return (T) new HorarioViewModel(appContainer.getMenuRepository());
        }
        throw new IllegalArgumentException("ViewModel no registrado: " + modelClass.getName());
    }
}
