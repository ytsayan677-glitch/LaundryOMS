package laundry.model;

public enum Role {
    ADMIN("Administrator"), STAFF("Counter Staff");

    private final String label;

    Role(String label) { this.label = label; }

    public String getLabel() { return label; }
}
