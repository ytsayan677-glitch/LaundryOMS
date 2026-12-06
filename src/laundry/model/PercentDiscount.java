package laundry.model;

public class PercentDiscount extends Discount {
    private final double percent;

    public PercentDiscount(double percent) {
        this.percent = Math.max(0, Math.min(100, percent));
    }

    @Override public double amountOff(double amount) { return amount * percent / 100.0; }
    @Override public String encode() { return "PERCENT:" + percent; }
    @Override public String describe() { return trim(percent) + "% off"; }

    private static String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
