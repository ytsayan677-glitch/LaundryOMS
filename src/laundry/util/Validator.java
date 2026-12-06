package laundry.util;

import laundry.exception.ValidationException;

import java.util.regex.Pattern;

/** Central place for all input validation rules (name, phone, e-mail, money ...). */
public final class Validator {
    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,59}$");
    private static final Pattern PHONE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validator() {
    }

    public static String name(String value) throws ValidationException {
        String v = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (!NAME.matcher(v).matches()) {
            throw new ValidationException("Name must be 2-60 characters and contain letters only.");
        }
        return v;
    }

    public static String phone(String value) throws ValidationException {
        String v = value == null ? "" : value.trim();
        if (!PHONE.matcher(v).matches()) {
            throw new ValidationException("Phone must be a valid 10 digit mobile number (starts with 6-9).");
        }
        return v;
    }

    /** E-mail is optional: an empty value is accepted. */
    public static String email(String value) throws ValidationException {
        String v = value == null ? "" : value.trim();
        if (!v.isEmpty() && !EMAIL.matcher(v).matches()) {
            throw new ValidationException("E-mail address is not valid.");
        }
        return v;
    }

    public static String text(String value, int max, String field) throws ValidationException {
        String v = value == null ? "" : value.trim();
        if (v.length() > max) {
            throw new ValidationException(field + " must be at most " + max + " characters.");
        }
        return v;
    }

    /** Parses a non-negative number. Empty text means 0. */
    public static double amount(String value, String field) throws ValidationException {
        String v = value == null ? "" : value.trim().replace(",", "");
        if (v.isEmpty()) {
            return 0;
        }
        try {
            double d = Double.parseDouble(v);
            if (d < 0 || Double.isNaN(d) || Double.isInfinite(d)) {
                throw new ValidationException(field + " cannot be negative.");
            }
            return d;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
    }

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
