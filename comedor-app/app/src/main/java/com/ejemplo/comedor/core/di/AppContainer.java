package com.ejemplo.comedor.core.di;

import android.content.Context;

import androidx.annotation.NonNull;

import com.ejemplo.comedor.core.common.AppExecutors;
import com.ejemplo.comedor.core.network.ApiConfig;
import com.ejemplo.comedor.core.network.VolleyClient;
import com.ejemplo.comedor.data.local.SessionManager;
import com.ejemplo.comedor.data.remote.AlumnoTicketRemoteDataSource;
import com.ejemplo.comedor.data.remote.AuthRemoteDataSource;
import com.ejemplo.comedor.data.remote.MenuRemoteDataSource;
import com.ejemplo.comedor.data.remote.SecretariaReportesRemoteDataSource;
import com.ejemplo.comedor.data.remote.SecretariaSaldoRemoteDataSource;
import com.ejemplo.comedor.data.remote.StockRemoteDataSource;
import com.ejemplo.comedor.data.remote.TurnosRemoteDataSource;
import com.ejemplo.comedor.data.remote.ValidadorRemoteDataSource;
import com.ejemplo.comedor.data.repository.AlumnoTicketRepository;
import com.ejemplo.comedor.data.repository.AuthRepository;
import com.ejemplo.comedor.data.repository.MenuRepository;
import com.ejemplo.comedor.data.repository.SecretariaReportesRepository;
import com.ejemplo.comedor.data.repository.SecretariaSaldoRepository;
import com.ejemplo.comedor.data.repository.SessionRepository;
import com.ejemplo.comedor.data.repository.StockRepository;
import com.ejemplo.comedor.data.repository.ValidadorRepository;

/**
 * Contenedor manual de dependencias con ciclo de vida de aplicación.
 * Centraliza la creación de componentes compartidos de red, ejecutores y repositorios.
 */
public class AppContainer {

    private final Context applicationContext;
    private final AppExecutors appExecutors;
    private final ApiConfig apiConfig;
    private final VolleyClient volleyClient;
    private final ViewModelFactory viewModelFactory;
    private final MenuRepository menuRepository;
    private final SessionRepository sessionRepository;
    private final StockRepository stockRepository;
    private final SecretariaSaldoRepository secretariaSaldoRepository;
    private final SecretariaReportesRepository secretariaReportesRepository;
    private final AlumnoTicketRepository alumnoTicketRepository;
    private final ValidadorRepository validadorRepository;
    private final AuthRepository authRepository;

    public AppContainer(@NonNull Context context) {
        this.applicationContext = context.getApplicationContext();
        this.appExecutors = new AppExecutors();
        this.apiConfig = new ApiConfig();
        this.volleyClient = new VolleyClient(this.applicationContext);
        SessionManager sessionManager = new SessionManager();
        TurnosRemoteDataSource turnosRemoteDataSource = new TurnosRemoteDataSource(this.volleyClient, this.apiConfig);
        this.menuRepository = new MenuRepository(
                new MenuRemoteDataSource(this.volleyClient, this.apiConfig),
                turnosRemoteDataSource
        );
        this.sessionRepository = new SessionRepository(sessionManager);
        this.stockRepository = new StockRepository(new StockRemoteDataSource(this.volleyClient, this.apiConfig));
        this.secretariaSaldoRepository = new SecretariaSaldoRepository(
                new SecretariaSaldoRemoteDataSource(this.volleyClient, this.apiConfig)
        );
        this.secretariaReportesRepository = new SecretariaReportesRepository(
                new SecretariaReportesRemoteDataSource(this.volleyClient, this.apiConfig)
        );
        this.alumnoTicketRepository = new AlumnoTicketRepository(
                new AlumnoTicketRemoteDataSource(this.volleyClient, this.apiConfig),
                turnosRemoteDataSource,
                sessionManager,
                this.appExecutors
        );
        this.validadorRepository = new ValidadorRepository(
                new ValidadorRemoteDataSource(this.volleyClient, this.apiConfig),
                turnosRemoteDataSource
        );
        this.authRepository = new AuthRepository(
                new AuthRemoteDataSource(this.volleyClient, this.apiConfig),
                sessionManager,
                this.volleyClient
        );
        this.viewModelFactory = new ViewModelFactory(this);
    }

    @NonNull
    public Context getApplicationContext() {
        return applicationContext;
    }

    @NonNull
    public AppExecutors getAppExecutors() {
        return appExecutors;
    }

    @NonNull
    public ApiConfig getApiConfig() {
        return apiConfig;
    }

    @NonNull
    public VolleyClient getVolleyClient() {
        return volleyClient;
    }

    @NonNull
    public ViewModelFactory getViewModelFactory() {
        return viewModelFactory;
    }

    @NonNull
    public MenuRepository getMenuRepository() {
        return menuRepository;
    }

    @NonNull
    public SessionRepository getSessionRepository() {
        return sessionRepository;
    }

    @NonNull
    public StockRepository getStockRepository() {
        return stockRepository;
    }

    @NonNull
    public SecretariaSaldoRepository getSecretariaSaldoRepository() {
        return secretariaSaldoRepository;
    }

    @NonNull
    public SecretariaReportesRepository getSecretariaReportesRepository() {
        return secretariaReportesRepository;
    }

    @NonNull
    public AlumnoTicketRepository getAlumnoTicketRepository() {
        return alumnoTicketRepository;
    }

    @NonNull
    public ValidadorRepository getValidadorRepository() {
        return validadorRepository;
    }

    @NonNull
    public AuthRepository getAuthRepository() {
        return authRepository;
    }
}
