package group39.service;

import group39.model.BaseRecord;
import group39.util.FileHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

final class StudentRecords {
    private StudentRecords() { }

    static <T> List<T> read(String file, Function<String, T> parse) {
        List<T> records = new ArrayList<>();
        for (String line : FileHandler.readLines(file)) {
            try {
                records.add(parse.apply(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("Skipping an invalid record in " + file + ": " + ex.getMessage());
            }
        }
        return records;
    }

    static void save(String file, String header, List<? extends BaseRecord> records) {
        FileHandler.writeAll(file, header, records.stream().map(BaseRecord::toFileLine).toList());
    }
}
