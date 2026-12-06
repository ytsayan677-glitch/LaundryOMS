package laundry.model;

/**
 * One line of an order: garment + service + quantity. The unit price is frozen when the line is
 * created, so later price-list edits never change an existing bill.
 */
public class OrderItem implements Billable {
    private final GarmentType garment;
    private final ServiceType service;
    private final double unitPrice;
    private int quantity;

    public OrderItem(GarmentType garment, ServiceType service) {
        this(garment, service, 1);
    }

    /** Uses the price that is current in the {@link PriceBook}. */
    public OrderItem(GarmentType garment, ServiceType service, int quantity) {
        this(garment, service, quantity, PriceBook.rate(garment, service));
    }

    public OrderItem(GarmentType garment, ServiceType service, int quantity, double unitPrice) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1");
        this.garment = garment;
        this.service = service;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public GarmentType getGarment() { return garment; }
    public ServiceType getService() { return service; }
    public int getQuantity() { return quantity; }
    public void increase(int by) { this.quantity += by; }
    public double getUnitPrice() { return unitPrice; }

    @Override
    public double getAmount() {
        return unitPrice * quantity;
    }

    public boolean sameKind(OrderItem o) {
        return garment == o.garment && service == o.service && unitPrice == o.unitPrice;
    }
}
