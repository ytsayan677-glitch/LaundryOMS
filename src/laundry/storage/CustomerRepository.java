package laundry.storage;

import laundry.model.Customer;

import java.nio.file.Path;

public class CustomerRepository extends FileRepository<Customer> {
    public CustomerRepository(Path dir) {
        super(dir.resolve("customers.txt"));
        load();
    }

    @Override protected String idOf(Customer c) { return c.getId(); }

    @Override
    protected String[] toRow(Customer c) {
        return new String[]{c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress(),
                String.valueOf(c.getLoyaltyPoints())};
    }

    @Override
    protected Customer fromRow(String[] r) {
        return new Customer(r[0], r[1], r[2], r[3], r[4], Integer.parseInt(r[5]));
    }
}
