package group39.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// Centralises date and time operations across the system
public final class DateUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() { }

    // Retrieves the current date and time
    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    // Converts text into a date and validates its format
    public static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value, DATE_FORMAT);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new IllegalArgumentException("Date must use yyyy-MM-dd format.", ex);
        }
    }

    public static String formatDate(LocalDate value) {
        if (value == null) throw new IllegalArgumentException("Date is required.");
        return DATE_FORMAT.format(value);
    }

    // Converts text into a time and validates its format
    public static LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value, TIME_FORMAT);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new IllegalArgumentException("Time must use HH:mm format.", ex);
        }
    }

    public static String formatTime(LocalTime value) {
        if (value == null) throw new IllegalArgumentException("Time is required.");
        return TIME_FORMAT.format(value);
    }
}
