package laundry.exception;

/** Thrown when a customer / order / user cannot be found. */
public class NotFoundException extends LaundryException {
    public NotFoundException(String what, String id) {
        super(what + " not found: " + id);
    }
}
