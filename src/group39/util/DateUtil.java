package group39.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** The only place where application code obtains the current date/time or parses date/time text. */
public final class DateUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() { }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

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
