package com.bloodbank;

import com.bloodbank.config.AppConfig;
import com.bloodbank.db.DatabaseConnection;
import com.bloodbank.db.DatabaseSetup;
import com.bloodbank.exception.BloodBankException;
import com.bloodbank.observer.StockMonitor;
import com.bloodbank.repository.BloodBagRepository;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.RequestRepository;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.service.AuthService;
import com.bloodbank.service.DonorRules;
import com.bloodbank.service.DonorService;
import com.bloodbank.service.RequestService;
import com.bloodbank.service.ScreeningService;
import com.bloodbank.service.StockService;
public class AppContext {
    private final AuthService authService;
    private final DonorService donorService;
    private final ScreeningService screeningService;
    private final StockService stockService;
    private final RequestService requestService;
    private final StockMonitor stockMonitor;

    private AppContext(AuthService authService, DonorService donorService, ScreeningService screeningService,
                       StockService stockService, RequestService requestService, StockMonitor stockMonitor) {
        this.authService = authService;
        this.donorService = donorService;
        this.screeningService = screeningService;
        this.stockService = stockService;
        this.requestService = requestService;
        this.stockMonitor = stockMonitor;
    }

    public static AppContext create() throws BloodBankException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        new DatabaseSetup(db).run();

        UserRepository users = new UserRepository(db);
        DonationRepository donations = new DonationRepository(db);
        BloodBagRepository bags = new BloodBagRepository(db);
        RequestRepository requests = new RequestRepository(db);

        DonorRules rules = new DonorRules();
        StockMonitor monitor = new StockMonitor(AppConfig.getInstance().getInt("stock.low.threshold", 3));
        StockService stock = new StockService(bags, donations, users, monitor);

        return new AppContext(
                new AuthService(users),
                new DonorService(users, donations, rules),
                new ScreeningService(users, donations, rules),
                stock,
                new RequestService(requests, bags, stock),
                monitor);
    }

    public AuthService getAuthService() {
        return authService;
    }
    public DonorService getDonorService() {
        return donorService;
    }
    public ScreeningService getScreeningService() {
        return screeningService;
    }
    public StockService getStockService() { return stockService; }
    public RequestService getRequestService() {
        return requestService;
    }
    public StockMonitor getStockMonitor() {
        return stockMonitor;
    }
}
