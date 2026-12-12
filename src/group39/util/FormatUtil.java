package group39.util;

import java.util.Locale;

// Used to provide consistent number formatting for text files and the GUI
public final class FormatUtil {
    private FormatUtil() { }

    // Formats decimal numbers using a fixed number of decimal places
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
