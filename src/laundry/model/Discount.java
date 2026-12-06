package laundry.model;

/** Abstract discount rule. Concrete rules decide how much is taken off a bill. */
public abstract class Discount {
    public abstract double amountOff(double amount);

    /** Text stored in the data file, e.g. {@code PERCENT:10}. */
    public abstract String encode();

    /** Short human readable description, e.g. "10% off". */
    public abstract String describe();

    public static Discount parse(String text) {
        if (text == null || text.isBlank() || text.equals("NONE")) return new NoDiscount();
        String[] p = text.split(":");
        try {
            double v = Double.parseDouble(p[1]);
            if (p[0].equals("PERCENT")) return new PercentDiscount(v);
            if (p[0].equals("FLAT")) return new FlatDiscount(v);
        } catch (RuntimeException ignored) {
            // fall through to "no discount" for corrupt data
        }
        return new NoDiscount();
    }
}
