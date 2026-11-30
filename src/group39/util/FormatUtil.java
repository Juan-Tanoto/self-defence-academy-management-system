package group39.util;

import java.util.Locale;

/** Locale-independent formatting for numbers stored in text files and shown in the UI. */
public final class FormatUtil {
    private FormatUtil() { }

    public static String decimal(double value, int digits) {
        if (digits < 0 || digits > 10) {
            throw new IllegalArgumentException("Decimal digits must be between 0 and 10.");
        }
        return String.format(Locale.US, "%." + digits + "f", value);
    }

    public static String money(double value) {
        return "RM " + decimal(value, 2);
    }

    public static String percent(double value) {
        return decimal(value, 1) + "%";
    }
}
