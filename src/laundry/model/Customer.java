package laundry.model;

/** A laundry customer. Inherits identity data from {@link Person}. */
public class Customer extends Person {
    private String address;
    private int loyaltyPoints;

    public Customer(String id, String name, String phone, String email, String address) {
        this(id, name, phone, email, address, 0);
    }

    public Customer(String id, String name, String phone, String email, String address, int points) {
        super(id, name, phone, email);
        this.address = address;
        this.loyaltyPoints = points;
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getLoyaltyPoints() { return loyaltyPoints; }

    public void addPoints(int points) {
        if (points > 0) loyaltyPoints += points;
    }
}
