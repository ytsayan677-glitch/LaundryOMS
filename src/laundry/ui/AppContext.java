package laundry.ui;

import laundry.model.Staff;
import laundry.service.AuthService;
import laundry.service.CustomerService;
import laundry.service.OrderService;
import laundry.service.PriceService;
import laundry.service.SampleData;
import laundry.storage.CustomerRepository;
import laundry.storage.OrderRepository;
import laundry.storage.PriceRepository;
import laundry.storage.StaffRepository;

import java.nio.file.Path;

/** Holds the services shared by all screens (a tiny hand-made dependency container). */
public class AppContext {
    public final AuthService auth;
    public final CustomerService customers;
    public final OrderService orders;
    public final PriceService prices;
    public Staff currentUser;

    private AppContext(AuthService auth, CustomerService customers, OrderService orders, PriceService prices) {
        this.prices = prices;
        this.auth = auth;
        this.customers = customers;
        this.orders = orders;
    }

    public static AppContext create(Path dataDir) {
        CustomerRepository customerRepo = new CustomerRepository(dataDir);
        OrderRepository orderRepo = new OrderRepository(dataDir);
        StaffRepository staffRepo = new StaffRepository(dataDir);
        CustomerService customers = new CustomerService(customerRepo, orderRepo);
        OrderService orders = new OrderService(orderRepo, customerRepo);
        PriceService prices = new PriceService(new PriceRepository(dataDir));
        SampleData.seedIfEmpty(customers, orders);
        return new AppContext(new AuthService(staffRepo), customers, orders, prices);
    }
}
