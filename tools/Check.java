import laundry.exception.LaundryException;
import laundry.model.*;
import laundry.ui.AppContext;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Dev helper: executes the business rules for real and writes tab-separated results
 * (id, module, description, input, expected, actual, status) used to build the test plan.
 */
public class Check {
    static int pass, fail;
    static PrintWriter out;

    interface Body { String run() throws Exception; }

    /** Runs one test; expected is a fragment that must appear in the actual text. */
    static void t(String id, String module, String desc, String input, String expected, Body b) {
        String actual;
        try { actual = b.run(); } catch (LaundryException e) { actual = e.getMessage(); } catch (Exception e) { actual = e.toString(); }
        boolean ok = actual.contains(expected);
        if (ok) pass++; else fail++;
        String status = ok ? "Pass" : "Fail";
        System.out.println(status.toUpperCase() + "  " + id + "  " + actual);
        out.println(String.join("\t", id, module, desc, input, expected, actual.replace('\t', ' ').replace('\n', ' '), status));
    }

    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("lsoms-test");
        out = new PrintWriter(Files.newBufferedWriter(Path.of(a[0]), StandardCharsets.UTF_8));
        AppContext ctx = AppContext.create(dir);
        int base = ctx.orders.all().size();
        Customer[] cust = new Customer[1];
        Order[] ord = new Order[1];

        t("TC01", "Login", "Login with valid admin credentials", "admin / admin123", "Sayan Karmakar",
                () -> "Logged in as " + ctx.auth.login("admin", "admin123").getName());
        t("TC02", "Login", "Login with valid staff credentials", "staff / staff123", "Keya Karmakar",
                () -> "Logged in as " + ctx.auth.login("staff", "staff123").getName());
        t("TC03", "Login", "Login with wrong password", "admin / wrong", "Invalid username or password",
                () -> ctx.auth.login("admin", "wrong").getName());
        t("TC04", "Login", "Login with empty fields", "(empty) / (empty)", "enter both",
                () -> ctx.auth.login("", "").getName());

        t("TC05", "Customers", "Add customer with valid data", "Test User, 9876543210, t@x.com, Kolkata", "CU-",
                () -> { cust[0] = ctx.customers.add("Test User", "9876543210", "t@x.com", "Kolkata"); return "Created " + cust[0].getId(); });
        t("TC06", "Customers", "Duplicate phone number", "Dup, 9876543210", "already registered",
                () -> ctx.customers.add("Dup", "9876543210", "", "").getId());
        t("TC07", "Customers", "Name containing digits", "X1, 9123456780", "Name must be",
                () -> ctx.customers.add("X1", "9123456780", "", "").getId());
        t("TC08", "Customers", "Phone number not starting with 6-9", "Valid Name, 1234567890", "Phone must be",
                () -> ctx.customers.add("Valid Name", "1234567890", "", "").getId());
        t("TC09", "Customers", "Invalid e-mail address", "Valid Name, 9123456780, bad-mail", "E-mail address is not valid",
                () -> ctx.customers.add("Valid Name", "9123456780", "bad-mail", "").getId());

        List<OrderItem> items = List.of(new OrderItem(GarmentType.SHIRT, ServiceType.WASH_IRON, 5),
                new OrderItem(GarmentType.SUIT, ServiceType.DRY_CLEAN, 1));
        t("TC10", "Orders", "Create order: 5 shirts wash&iron + 1 suit dry clean, express, 10% discount", "subtotal 520, express, 10%", "614.25",
                () -> { ord[0] = ctx.orders.create(cust[0].getId(), items, LocalDate.now().plusDays(3), true, new PercentDiscount(10), "n");
                    return "Order " + ord[0].getId() + " total = " + ord[0].getTotal(); });
        t("TC11", "Orders", "Create order without any item", "no items", "at least one item",
                () -> ctx.orders.create(cust[0].getId(), List.of(), LocalDate.now(), false, new NoDiscount(), "").getId());
        t("TC12", "Orders", "Create order with due date before order date", "due = yesterday", "Due date cannot be before",
                () -> ctx.orders.create(cust[0].getId(), items, LocalDate.now().minusDays(1), false, new NoDiscount(), "").getId());
        t("TC13", "Payments", "Payment larger than the balance", "Rs 99999", "exceeds",
                () -> { ctx.orders.pay(ord[0].getId(), 99999); return "accepted"; });
        t("TC14", "Payments", "Valid partial payment", "Rs 200", "414.25",
                () -> "Balance = " + ctx.orders.pay(ord[0].getId(), 200).getBalance());
        t("TC15", "Orders", "Advance order through the status flow", "3 x advance", "Delivered",
                () -> { ctx.orders.advance(ord[0].getId()); ctx.orders.advance(ord[0].getId());
                    return "Status = " + ctx.orders.advance(ord[0].getId()).getStatus().getLabel(); });
        t("TC16", "Orders", "Advance a delivered order", "advance again", "already delivered",
                () -> ctx.orders.advance(ord[0].getId()).getStatus().getLabel());
        t("TC17", "Orders", "Cancel a delivered order", "cancel", "cannot be cancelled",
                () -> ctx.orders.cancel(ord[0].getId()).getStatus().getLabel());
        t("TC18", "Customers", "Loyalty points credited on delivery", "total 614.25 / 10", "61",
                () -> "Points = " + ctx.customers.get(cust[0].getId()).getLoyaltyPoints());
        t("TC19", "Customers", "Delete customer who has orders", "delete Test User", "existing orders",
                () -> { ctx.customers.delete(cust[0].getId()); return "deleted"; });

        t("TC20", "Price list", "Edit price of Shirt / Wash & Fold to 25", "25.00", "25.0",
                () -> { Map<ServiceType, Double> m = new EnumMap<>(ServiceType.class);
                    for (ServiceType s : ServiceType.values()) m.put(s, PriceBook.rate(GarmentType.SHIRT, s));
                    m.put(ServiceType.WASH_FOLD, 25.0);
                    ctx.prices.update(GarmentType.SHIRT, m);
                    return "New item price = " + new OrderItem(GarmentType.SHIRT, ServiceType.WASH_FOLD, 1).getUnitPrice(); });
        t("TC21", "Price list", "Old bill keeps its price after a price edit", "order TC10 total", "614.25",
                () -> "Old order total = " + ctx.orders.get(ord[0].getId()).getTotal());
        t("TC22", "Price list", "Price of zero is rejected", "Dry Clean = 0", "greater than zero",
                () -> { Map<ServiceType, Double> m = new EnumMap<>(ServiceType.class);
                    for (ServiceType s : ServiceType.values()) m.put(s, PriceBook.rate(GarmentType.SHIRT, s));
                    m.put(ServiceType.DRY_CLEAN, 0.0);
                    ctx.prices.update(GarmentType.SHIRT, m); return "accepted"; });
        t("TC23", "Price list", "Reset garment to standard price", "reset Shirt", "20.0",
                () -> { ctx.prices.reset(GarmentType.SHIRT); return "Price = " + PriceBook.rate(GarmentType.SHIRT, ServiceType.WASH_FOLD); });

        t("TC24", "Storage", "Data is saved to file and reloaded after restart", "restart application", "orders",
                () -> { AppContext again = AppContext.create(dir);
                    boolean ok = again.orders.all().size() == base + 1 && again.orders.get(ord[0].getId()).getTotal() == ord[0].getTotal();
                    return (ok ? "orders reloaded: " : "MISMATCH: ") + again.orders.all().size(); });
        t("TC25", "Billing", "Printed bill contains total and shop name", "order TC10", "FRESHFOLD",
                () -> { String s = ord[0].toInvoiceText(cust[0]); return s.contains("TOTAL") ? "Invoice text has TOTAL line, " + s.split("\n")[1].trim() : "missing"; });

        out.close();
        System.out.println("\n" + pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }
}
