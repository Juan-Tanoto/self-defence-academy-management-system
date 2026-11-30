package group39.util;

import java.util.List;
import java.util.Locale;

/** Generates PREFIX + at least three digits, using the largest existing suffix. */
public final class IdGenerator {
    private IdGenerator() { }

    public static String next(String fileName, String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("ID prefix is required.");
        }
        int highest = 0;
        List<String> lines = FileHandler.readLines(fileName);
        for (String line : lines) {
            if (line == null) continue;
            String[] columns = line.split("\\|", -1);
            if (columns.length == 0 || !columns[0].startsWith(prefix)) continue;
            String suffix = columns[0].substring(prefix.length());
            if (suffix.matches("\\d+")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(suffix));
                } catch (NumberFormatException ignored) {
                    // A suffix larger than Integer.MAX_VALUE cannot be used as a practical next ID.
                }
            }
        }
        return String.format(Locale.US, "%s%03d", prefix, highest + 1);
    }
}
