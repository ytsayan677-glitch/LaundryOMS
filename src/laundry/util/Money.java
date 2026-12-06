package laundry.util;

import java.text.DecimalFormat;

/** Formats rupee amounts consistently across the UI and invoices. */
public final class Money {
    private static final DecimalFormat FMT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat WHOLE = new DecimalFormat("#,##0");

    private Money() {
    }

    public static String fmt(double v) {
        return "₹" + FMT.format(v);
    }

    public static String whole(double v) {
        return "₹" + WHOLE.format(Math.round(v));
    }

    public static String compact(double v) {
        if (v >= 100000) return "₹" + String.format("%.1fL", v / 100000);
        if (v >= 1000) return "₹" + String.format("%.1fk", v / 1000);
        return "₹" + Math.round(v);
    }
}
