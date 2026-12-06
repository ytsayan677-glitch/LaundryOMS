package laundry.service;

import laundry.exception.LaundryException;
import laundry.exception.NotFoundException;
import laundry.exception.ValidationException;
import laundry.model.Customer;
import laundry.model.Order;
import laundry.storage.CustomerRepository;
import laundry.storage.OrderRepository;
import laundry.util.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CustomerService {
    private final CustomerRepository customers;
    private final OrderRepository orders;

    public CustomerService(CustomerRepository customers, OrderRepository orders) {
        this.customers = customers;
        this.orders = orders;
    }

    public List<Customer> all() {
        List<Customer> list = customers.findAll();
        list.sort(Comparator.comparing(c -> c.getName().toLowerCase()));
        return list;
    }

    public Customer get(String id) throws NotFoundException {
        return customers.findById(id).orElseThrow(() -> new NotFoundException("Customer", id));
    }

    public Customer add(String name, String phone, String email, String address) throws LaundryException {
        String n = Validator.name(name);
        String p = Validator.phone(phone);
        String e = Validator.email(email);
        String a = Validator.text(address, 120, "Address");
        ensurePhoneFree(p, null);
        Customer c = new Customer(nextId(), n, p, e, a);
        customers.save(c);
        return c;
    }

    public Customer update(String id, String name, String phone, String email, String address) throws LaundryException {
        Customer c = get(id);
        String n = Validator.name(name);
        String p = Validator.phone(phone);
        String e = Validator.email(email);
        String a = Validator.text(address, 120, "Address");
        ensurePhoneFree(p, id);
        c.setName(n);
        c.setPhone(p);
        c.setEmail(e);
        c.setAddress(a);
        customers.save(c);
        return c;
    }

    public void delete(String id) throws LaundryException {
        Customer c = get(id);
        for (Order o : orders.findAll()) {
            if (o.getCustomerId().equals(id)) {
                throw new ValidationException(c.getName() + " has existing orders and cannot be deleted.");
            }
        }
        customers.delete(id);
    }

    public void save(Customer c) {
        customers.save(c);
    }

    public List<Customer> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Customer> out = new ArrayList<>();
        for (Customer c : all()) {
            if (q.isEmpty() || c.getName().toLowerCase().contains(q) || c.getPhone().contains(q)
                    || c.getId().toLowerCase().contains(q) || c.getEmail().toLowerCase().contains(q)) {
                out.add(c);
            }
        }
        return out;
    }

    private void ensurePhoneFree(String phone, String ownId) throws ValidationException {
        for (Customer c : customers.findAll()) {
            if (c.getPhone().equals(phone) && !c.getId().equals(ownId)) {
                throw new ValidationException("Phone number is already registered to " + c.getName() + ".");
            }
        }
    }

    private String nextId() {
        int max = 0;
        for (Customer c : customers.findAll()) {
            max = Math.max(max, Integer.parseInt(c.getId().substring(3)));
        }
        return String.format("CU-%03d", max + 1);
    }
}
