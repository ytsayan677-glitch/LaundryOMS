package laundry.service;

import laundry.exception.LaundryException;
import laundry.exception.NotFoundException;
import laundry.exception.ValidationException;
import laundry.model.*;
import laundry.storage.CustomerRepository;
import laundry.storage.OrderRepository;

import java.time.LocalDate;
import java.util.*;

/** Business logic for orders, billing, payments and dashboard statistics. */
public class OrderService {
    /** Numbers shown on the dashboard cards. */
    public record Summary(int totalOrders, int activeOrders, double collected, double outstanding, int dueSoon) {
    }

    private final OrderRepository orders;
    private final CustomerRepository customers;

    public OrderService(OrderRepository orders, CustomerRepository customers) {
        this.orders = orders;
        this.customers = customers;
    }

    // ---- queries ----------------------------------------------------------------------------

    public List<Order> all() {
        List<Order> list = orders.findAll();
        list.sort(Comparator.comparing(Order::getId).reversed());
        return list;
    }

    public Order get(String id) throws NotFoundException {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }

    public List<Order> search(String query, OrderStatus status) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Order> out = new ArrayList<>();
        for (Order o : all()) {
            if (status != null && o.getStatus() != status) continue;
            if (!q.isEmpty()) {
                String name = customers.findById(o.getCustomerId()).map(Customer::getName).orElse("").toLowerCase();
                if (!o.getId().toLowerCase().contains(q) && !name.contains(q)) continue;
            }
            out.add(o);
        }
        return out;
    }

    public int countForCustomer(String customerId) {
        int n = 0;
        for (Order o : orders.findAll()) if (o.getCustomerId().equals(customerId)) n++;
        return n;
    }

    // ---- commands ---------------------------------------------------------------------------

    public static LocalDate suggestDueDate(LocalDate from, List<OrderItem> items, boolean express) {
        int days = 1;
        for (OrderItem i : items) days = Math.max(days, i.getService().getTurnaroundDays());
        if (express) days = Math.max(1, days / 2);
        return from.plusDays(days);
    }

    public Order create(String customerId, List<OrderItem> items, LocalDate dueDate, boolean express,
                        Discount discount, String notes) throws LaundryException {
        return create(customerId, items, LocalDate.now(), dueDate, express, discount, notes);
    }

    public Order create(String customerId, List<OrderItem> items, LocalDate orderDate, LocalDate dueDate,
                        boolean express, Discount discount, String notes) throws LaundryException {
        if (customerId == null || customers.findById(customerId).isEmpty()) {
            throw new ValidationException("Please select a customer for this order.");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Add at least one item to the order.");
        }
        if (dueDate == null || dueDate.isBefore(orderDate)) {
            throw new ValidationException("Due date cannot be before the order date.");
        }
        Order o = new Order(nextId(), customerId, orderDate, dueDate, express, discount, notes);
        for (OrderItem i : items) o.addItem(new OrderItem(i.getGarment(), i.getService(), i.getQuantity(), i.getUnitPrice()));
        orders.save(o);
        return o;
    }

    public Order advance(String id) throws LaundryException {
        Order o = get(id);
        o.advance();
        if (o.getStatus() == OrderStatus.DELIVERED) {
            customers.findById(o.getCustomerId()).ifPresent(c -> {
                c.addPoints((int) (o.getTotal() / 10));
                customers.save(c);
            });
        }
        orders.save(o);
        return o;
    }

    public Order cancel(String id) throws LaundryException {
        Order o = get(id);
        o.cancel();
        orders.save(o);
        return o;
    }

    public Order pay(String id, double amount) throws LaundryException {
        Order o = get(id);
        o.recordPayment(amount);
        orders.save(o);
        return o;
    }

    public void delete(String id) throws LaundryException {
        get(id);
        orders.delete(id);
    }

    // ---- statistics -------------------------------------------------------------------------

    public Summary summary() {
        int total = 0, active = 0, due = 0;
        double collected = 0, outstanding = 0;
        for (Order o : orders.findAll()) {
            total++;
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            collected += o.getAmountPaid();
            outstanding += Math.max(0, o.getBalance());
            if (o.getStatus().isActive()) {
                active++;
                if (!o.getDueDate().isAfter(LocalDate.now())) due++;
            }
        }
        return new Summary(total, active, collected, outstanding, due);
    }

    public LinkedHashMap<LocalDate, Double> revenueByDay(int days) {
        LinkedHashMap<LocalDate, Double> map = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) map.put(today.minusDays(i), 0.0);
        for (Order o : orders.findAll()) {
            if (o.getStatus() != OrderStatus.CANCELLED && map.containsKey(o.getOrderDate())) {
                map.merge(o.getOrderDate(), o.getTotal(), Double::sum);
            }
        }
        return map;
    }

    public EnumMap<OrderStatus, Integer> countByStatus() {
        EnumMap<OrderStatus, Integer> map = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) map.put(s, 0);
        for (Order o : orders.findAll()) map.merge(o.getStatus(), 1, Integer::sum);
        return map;
    }

    public EnumMap<ServiceType, Double> revenueByService() {
        EnumMap<ServiceType, Double> map = new EnumMap<>(ServiceType.class);
        for (ServiceType s : ServiceType.values()) map.put(s, 0.0);
        for (Order o : orders.findAll()) {
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItem i : o.getItems()) map.merge(i.getService(), i.getAmount(), Double::sum);
        }
        return map;
    }

    private String nextId() {
        int max = 0;
        for (Order o : orders.findAll()) max = Math.max(max, Integer.parseInt(o.getId().substring(3)));
        return String.format("LD-%04d", max + 1);
    }
}
