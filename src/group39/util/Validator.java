package group39.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

// Used to provide shared input validation rules for all modules
public final class Validator {

    // Regular expression patterns for different input formats
    private static final Pattern INTEGER = Pattern.compile("\\d+");
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{4,20}");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("\\d{9,12}");
    private static final Pattern PERSON_NAME = Pattern.compile("[\\p{L}][\\p{L} .'-]*");
    private static final Pattern MONEY = Pattern.compile("\\d+(?:\\.\\d{1,2})?");

    private Validator() { }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean hasPipe(String value) {
        return value != null && value.contains("|");
    }

    public static boolean isInteger(String value) {
        return value != null && INTEGER.matcher(value.trim()).matches();
    }

    // Validates date and time formats using DateUtil
    public static boolean isValidDate(String value) {
        try {
            DateUtil.parseDate(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public static boolean isValidTime(String value) {
        try {
            DateUtil.parseTime(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    // Ensures money values are positive with at most two decimal places
    public static boolean isValidMoney(String value) {
        String text = value == null ? "" : value.trim();
        if (!MONEY.matcher(text).matches()) return false;
        try {
            return new BigDecimal(text).compareTo(BigDecimal.ZERO) > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
    // Validates personal and account information
    public static boolean isValidPersonName(String value) {
        String text = value == null ? "" : value.trim();
        return text.length() >= 2 && text.length() <= 50
                && PERSON_NAME.matcher(text).matches();
    }

    public static boolean isValidEmail(String value) {
        String text = value == null ? "" : value.trim();
        return text.length() <= 254 && EMAIL.matcher(text).matches();
    }

    public static boolean isValidPhone(String value) {
        return value != null && PHONE.matcher(value.trim()).matches();
    }

    public static boolean isValidUsername(String value) {
        return value != null && USERNAME.matcher(value.trim()).matches();
    }

    public static boolean isValidPassword(String value) {
        return !isBlank(value) && value.length() >= 6 && !hasPipe(value)
                && !value.contains("\n") && !value.contains("\r");
    }
    
    // Validates required text and rejects characters that may affect file storage
    public static String requireText(String fieldLabel, String value, int minLen, int maxLen) {
        String label = (fieldLabel == null || fieldLabel.trim().isEmpty()) ? "Field" : fieldLabel.trim();
        if (isBlank(value)) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String text = value.trim();
        if (hasPipe(text)) {
            throw new IllegalArgumentException(label + " must not contain the | character.");
        }
        if (text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException(label + " must not contain line breaks.");
        }
        if (text.length() < minLen || text.length() > maxLen) {
            throw new IllegalArgumentException(label + " must be " + minLen + "-" + maxLen + " characters.");
        }
        return text;
    }
}
