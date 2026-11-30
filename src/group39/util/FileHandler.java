package group39.util;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** Centralised UTF-8 access to text files stored in the project's data folder. */
public final class FileHandler {
    public static final String DATA_DIR = "data";

    private FileHandler() { }

    public static void ensureFile(String fileName, String header) {
        Path path = resolve(fileName);
        try {
            Files.createDirectories(path.getParent());
            if (Files.notExists(path) || Files.size(path) == 0L) {
                Files.writeString(path, header + System.lineSeparator(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to prepare data file " + fileName + ".", ex);
        }
    }

    /** Returns data records only; the header and blank lines are omitted. */
    public static List<String> readLines(String fileName) {
        Path path = resolve(fileName);
        try {
            if (Files.notExists(path)) {
                return new ArrayList<>();
            }
            List<String> all = Files.readAllLines(path, StandardCharsets.UTF_8);
            List<String> records = new ArrayList<>();
            for (int i = 1; i < all.size(); i++) {
                String line = all.get(i);
                if (line != null && !line.trim().isEmpty()) {
                    records.add(line);
                }
            }
            return records;
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to read data file " + fileName + ".", ex);
        }
    }

    public static void writeAll(String fileName, String header, List<String> lines) {
        Path path = resolve(fileName);
        try {
            Files.createDirectories(path.getParent());
            List<String> output = new ArrayList<>();
            output.add(header);
            if (lines != null) {
                for (String line : lines) {
                    if (line != null && !line.trim().isEmpty()) {
                        output.add(line);
                    }
                }
            }
            Files.write(path, output, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to write data file " + fileName + ".", ex);
        }
    }

    public static void appendLine(String fileName, String line) {
        Path path = resolve(fileName);
        if (line == null || line.trim().isEmpty() || line.contains("\n") || line.contains("\r")) {
            throw new IllegalArgumentException("A valid data record is required.");
        }
        try {
            if (Files.notExists(path)) {
                throw new IOException("The data file has not been initialised. Call ensureFile first.");
            }
            // Insert a separator only if the existing file has no final newline.
            String separator = "";
            try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "r")) {
                if (file.length() > 0) {
                    file.seek(file.length() - 1);
                    int lastByte = file.read();
                    if (lastByte != '\n' && lastByte != '\r') {
                        separator = System.lineSeparator();
                    }
                }
            }
            Files.writeString(path, separator + line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to append to data file " + fileName + ".", ex);
        }
    }

    private static Path resolve(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name is required.");
        }
        Path name = Paths.get(fileName);
        if (name.getNameCount() != 1 || name.isAbsolute() || fileName.contains("..")) {
            throw new IllegalArgumentException("Use a plain file name without a folder path.");
        }
        return Paths.get(DATA_DIR).resolve(name);
    }
}
