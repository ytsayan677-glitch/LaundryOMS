package laundry.model;

/**
 * Laundry services. Every constant overrides {@link #rate(GarmentType)} with its own
 * pricing rule - an example of polymorphism inside an enum.
 */
public enum ServiceType {
    WASH_FOLD("Wash & Fold", 2) {
        @Override
        public double rate(GarmentType g) { return Math.round(g.getBasePrice()); }
    },
    WASH_IRON("Wash & Iron", 2) {
        @Override
        public double rate(GarmentType g) { return Math.round(g.getBasePrice() * 1.4); }
    },
    STEAM_IRON("Steam Iron", 1) {
        @Override
        public double rate(GarmentType g) { return Math.round(g.getBasePrice() * 0.6); }
    },
    DRY_CLEAN("Dry Clean", 4) {
        @Override
        public double rate(GarmentType g) { return Math.round(g.getBasePrice() * 3.0) + 20; }
    };

    private final String label;
    private final int turnaroundDays;

    ServiceType(String label, int turnaroundDays) {
        this.label = label;
        this.turnaroundDays = turnaroundDays;
    }

    /** Price for one piece of the given garment. */
    public abstract double rate(GarmentType garment);

    public String getLabel() { return label; }
    public int getTurnaroundDays() { return turnaroundDays; }

    @Override
    public String toString() { return label; }
}
