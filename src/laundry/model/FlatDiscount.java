package laundry.model;

public class FlatDiscount extends Discount {
    private final double value;

    public FlatDiscount(double value) {
        this.value = Math.max(0, value);
    }

    @Override public double amountOff(double amount) { return Math.min(value, amount); }
    @Override public String encode() { return "FLAT:" + value; }
    @Override public String describe() { return "₹" + Math.round(value) + " off"; }
}
