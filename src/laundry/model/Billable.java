package laundry.model;

/** Anything that can contribute an amount to a bill. */
public interface Billable {
    double getAmount();
}
