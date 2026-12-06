package laundry.storage;

import laundry.model.*;

import java.nio.file.Path;
import java.time.LocalDate;

/** Items of an order are packed in one column as GARMENT:SERVICE:QTY;GARMENT:SERVICE:QTY */
public class OrderRepository extends FileRepository<Order> {
    public OrderRepository(Path dir) {
        super(dir.resolve("orders.txt"));
        load();
    }

    @Override protected String idOf(Order o) { return o.getId(); }

    @Override
    protected String[] toRow(Order o) {
        StringBuilder items = new StringBuilder();
        for (OrderItem i : o.getItems()) {
            if (items.length() > 0) items.append(';');
            items.append(i.getGarment().name()).append(':').append(i.getService().name())
                    .append(':').append(i.getQuantity()).append(':').append(i.getUnitPrice());
        }
        return new String[]{o.getId(), o.getCustomerId(), o.getOrderDate().toString(), o.getDueDate().toString(),
                o.getStatus().name(), String.valueOf(o.isExpress()), o.getDiscount().encode(),
                String.valueOf(o.getAmountPaid()), o.getNotes(), items.toString()};
    }

    @Override
    protected Order fromRow(String[] r) {
        Order o = new Order(r[0], r[1], LocalDate.parse(r[2]), LocalDate.parse(r[3]),
                Boolean.parseBoolean(r[5]), Discount.parse(r[6]), r[8]);
        o.setStatus(OrderStatus.valueOf(r[4]));
        o.setAmountPaid(Double.parseDouble(r[7]));
        if (!r[9].isEmpty()) {
            for (String part : r[9].split(";")) {
                String[] p = part.split(":");
                GarmentType g = GarmentType.valueOf(p[0]);
                ServiceType s = ServiceType.valueOf(p[1]);
                // older files have no stored price: fall back to the standard rate
                double price = p.length > 3 ? Double.parseDouble(p[3]) : s.rate(g);
                o.addItem(new OrderItem(g, s, Integer.parseInt(p[2]), price));
            }
        }
        return o;
    }
}
