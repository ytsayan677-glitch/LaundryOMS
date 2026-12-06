package laundry.model;

/** Abstract base class for every human actor in the system (Customer, Staff). */
public abstract class Person {
    private final String id;
    private String name;
    private String phone;
    private String email;

    protected Person(String id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /** Each subclass describes its own role - polymorphism through abstraction. */
    public abstract String getRole();

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getInitials() {
        String[] parts = name.trim().split("\\s+");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[parts.length - 1].substring(0, 1);
        return s.toUpperCase();
    }

    @Override
    public String toString() {
        return name + "  ·  " + phone;
    }
}
