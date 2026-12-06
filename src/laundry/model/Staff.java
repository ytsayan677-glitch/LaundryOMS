package laundry.model;

/** A shop employee who can log in to the system. */
public class Staff extends Person {
    private final String username;
    private String passwordHash;
    private final Role role;

    public Staff(String id, String name, String phone, String email, String username, String passwordHash, Role role) {
        super(id, name, phone, email);
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    @Override
    public String getRole() {
        return role.getLabel();
    }

    public Role getRoleType() { return role; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String hash) { this.passwordHash = hash; }
}
