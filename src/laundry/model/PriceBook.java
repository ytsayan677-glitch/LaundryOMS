package laundry.model;

import java.util.HashMap;
import java.util.Map;

/**
 * The shop's current price list. Standard rates come from {@link ServiceType#rate(GarmentType)};
 * the administrator can override any garment/service price, and overrides are stored by PriceService.
 */
public final class PriceBook {
    private static final Map<String, Double> OVERRIDES = new HashMap<>();

    private PriceBook() {
    }

    public static String key(GarmentType g, ServiceType s) {
        return g.name() + ":" + s.name();
    }

    /** Price that new orders are charged right now. */
    public static double rate(GarmentType g, ServiceType s) {
        Double custom = OVERRIDES.get(key(g, s));
        return custom != null ? custom : s.rate(g);
    }

    public static double standardRate(GarmentType g, ServiceType s) {
        return s.rate(g);
    }

    public static boolean isCustom(GarmentType g, ServiceType s) {
        return OVERRIDES.containsKey(key(g, s));
    }

    public static void set(GarmentType g, ServiceType s, double price) {
        OVERRIDES.put(key(g, s), price);
    }

    public static void reset(GarmentType g, ServiceType s) {
        OVERRIDES.remove(key(g, s));
    }

    public static void clear() {
        OVERRIDES.clear();
    }
}
