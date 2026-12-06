package laundry.model;

/** Catalogue of garments with their base wash price (in rupees per piece). */
public enum GarmentType {
    SHIRT("Shirt", 20),
    TSHIRT("T-Shirt", 18),
    TROUSER("Trousers", 25),
    JEANS("Jeans", 30),
    KURTA("Kurta", 30),
    SAREE("Saree", 60),
    SUIT("Suit / Blazer", 120),
    JACKET("Jacket", 90),
    BEDSHEET("Bed Sheet", 50),
    BLANKET("Blanket", 150),
    CURTAIN("Curtain (per panel)", 80),
    TOWEL("Towel", 20);

    private final String label;
    private final double basePrice;

    GarmentType(String label, double basePrice) {
        this.label = label;
        this.basePrice = basePrice;
    }

    public String getLabel() { return label; }
    public double getBasePrice() { return basePrice; }

    @Override
    public String toString() { return label; }
}
