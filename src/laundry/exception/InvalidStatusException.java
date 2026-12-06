package laundry.exception;

/** Thrown when an order is pushed through an illegal status transition. */
public class InvalidStatusException extends LaundryException {
    public InvalidStatusException(String message) {
        super(message);
    }
}
