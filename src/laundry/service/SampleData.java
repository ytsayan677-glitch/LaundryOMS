package laundry.service;

import laundry.model.*;

import java.time.LocalDate;
import java.util.List;

/** Inserts a few realistic records the very first time the application runs. */
public final class SampleData {
    private SampleData() {
    }

    public static void seedIfEmpty(CustomerService customers, OrderService orders) {
        if (!customers.all().isEmpty() || !orders.all().isEmpty()) return;
        try {
            String[][] people = {
                    {"Ananya Sen", "9831100201", "ananya.sen@mail.com", "12/A Park Street, Kolkata"},
                    {"Rahul Mukherjee", "9830200302", "rahul.m@mail.com", "45 Lake Gardens, Kolkata"},
                    {"Priya Sharma", "9874300403", "priya.sharma@mail.com", "B-7 Salt Lake, Sector V"},
                    {"Debashis Roy", "9903400504", "", "8 Gariahat Road, Kolkata"},
                    {"Meera Iyer", "9748500605", "meera.iyer@mail.com", "21 Behala Chowrasta"},
                    {"Arjun Banerjee", "9679600706", "arjun.b@mail.com", "3 Dum Dum Park"}
            };
            Customer[] c = new Customer[people.length];
            for (int i = 0; i < people.length; i++) {
                c[i] = customers.add(people[i][0], people[i][1], people[i][2], people[i][3]);
            }
            LocalDate t = LocalDate.now();
            // customer, daysAgo, express, discount, advanceStatuses, paidFraction, items...
            place(orders, c[0], t.minusDays(6), false, new NoDiscount(), 3, 1.0,
                    item(GarmentType.SHIRT, ServiceType.WASH_IRON, 5), item(GarmentType.TROUSER, ServiceType.WASH_IRON, 3));
            place(orders, c[1], t.minusDays(6), false, new PercentDiscount(10), 3, 1.0,
                    item(GarmentType.BEDSHEET, ServiceType.WASH_FOLD, 4), item(GarmentType.TOWEL, ServiceType.WASH_FOLD, 6));
            place(orders, c[2], t.minusDays(5), true, new NoDiscount(), 3, 1.0,
                    item(GarmentType.SAREE, ServiceType.DRY_CLEAN, 2), item(GarmentType.KURTA, ServiceType.DRY_CLEAN, 2));
            place(orders, c[3], t.minusDays(4), false, new NoDiscount(), 3, 1.0,
                    item(GarmentType.JEANS, ServiceType.WASH_FOLD, 4), item(GarmentType.TSHIRT, ServiceType.WASH_FOLD, 6));
            place(orders, c[4], t.minusDays(4), false, new FlatDiscount(50), 3, 1.0,
                    item(GarmentType.SUIT, ServiceType.DRY_CLEAN, 1), item(GarmentType.SHIRT, ServiceType.STEAM_IRON, 4));
            place(orders, c[5], t.minusDays(3), false, new NoDiscount(), 2, 0.5,
                    item(GarmentType.BLANKET, ServiceType.DRY_CLEAN, 2));
            place(orders, c[0], t.minusDays(3), true, new NoDiscount(), 3, 1.0,
                    item(GarmentType.SHIRT, ServiceType.STEAM_IRON, 8), item(GarmentType.TROUSER, ServiceType.STEAM_IRON, 4));
            place(orders, c[2], t.minusDays(2), false, new NoDiscount(), 2, 0.0,
                    item(GarmentType.CURTAIN, ServiceType.WASH_FOLD, 6));
            place(orders, c[1], t.minusDays(2), false, new NoDiscount(), 1, 0.4,
                    item(GarmentType.JACKET, ServiceType.DRY_CLEAN, 2), item(GarmentType.TROUSER, ServiceType.DRY_CLEAN, 2));
            place(orders, c[3], t.minusDays(1), false, new PercentDiscount(5), 1, 0.0,
                    item(GarmentType.SHIRT, ServiceType.WASH_IRON, 6), item(GarmentType.JEANS, ServiceType.WASH_IRON, 2));
            place(orders, c[4], t.minusDays(1), true, new NoDiscount(), 0, 0.5,
                    item(GarmentType.SAREE, ServiceType.WASH_IRON, 3));
            place(orders, c[5], t, false, new NoDiscount(), 0, 0.0,
                    item(GarmentType.TSHIRT, ServiceType.WASH_FOLD, 10), item(GarmentType.TOWEL, ServiceType.WASH_FOLD, 4));
            place(orders, c[0], t, false, new NoDiscount(), 1, 1.0,
                    item(GarmentType.BEDSHEET, ServiceType.WASH_IRON, 3), item(GarmentType.KURTA, ServiceType.WASH_IRON, 4));
            Order cancelled = place(orders, c[2], t.minusDays(2), false, new NoDiscount(), 0, 0.0,
                    item(GarmentType.JACKET, ServiceType.WASH_FOLD, 1));
            orders.cancel(cancelled.getId());
        } catch (Exception e) {
            System.err.println("Sample data could not be created: " + e.getMessage());
        }
    }

    private static OrderItem item(GarmentType g, ServiceType s, int q) {
        return new OrderItem(g, s, q);
    }

    private static Order place(OrderService svc, Customer c, LocalDate date, boolean express, Discount d,
                               int advances, double paidFraction, OrderItem... items) throws Exception {
        List<OrderItem> list = List.of(items);
        Order o = svc.create(c.getId(), list, date, OrderService.suggestDueDate(date, list, express), express, d, "");
        for (int i = 0; i < advances; i++) svc.advance(o.getId());
        if (paidFraction > 0) {
            double amt = Math.round(o.getTotal() * paidFraction * 100.0) / 100.0;
            svc.pay(o.getId(), amt);
        }
        return svc.get(o.getId());
    }
}
