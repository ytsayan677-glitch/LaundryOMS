package laundry.model;

/** One edited price, as stored in prices.txt. */
public record PriceEntry(GarmentType garment, ServiceType service, double price) {
    public String id() {
        return PriceBook.key(garment, service);
    }
}
