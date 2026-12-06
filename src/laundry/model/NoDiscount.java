package laundry.model;

public class NoDiscount extends Discount {
    @Override public double amountOff(double amount) { return 0; }
    @Override public String encode() { return "NONE"; }
    @Override public String describe() { return "No discount"; }
}
