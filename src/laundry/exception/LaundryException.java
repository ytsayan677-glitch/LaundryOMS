package laundry.exception;

/** Base class of all checked, business-level errors raised by the application. */
public class LaundryException extends Exception {
    public LaundryException(String message) {
        super(message);
    }
}
