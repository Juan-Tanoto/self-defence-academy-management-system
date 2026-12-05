/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.service;

/**
 *
 * @author User
 */
import group39.model.ClassStatus;
import group39.model.ClassStatus;
import group39.model.Discipline;
import group39.model.Discipline;
import group39.model.TrainingClass;
import group39.model.TrainingClass;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClassService {

    private static final Path FILE_PATH = Paths.get("data", "classes.txt");

    public List<TrainingClass> getAllClasses() {
        List<TrainingClass> list = new ArrayList<>();
        if (!Files.exists(FILE_PATH)) {
            return list;
        }
        try {
            for (String line : Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    list.add(TrainingClass.fromFileLine(trimmed));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read classes.txt", e);
        }
        return list;
    }

    public TrainingClass findById(String classId) {
        if (classId == null || classId.trim().isEmpty()) {
            return null;
        }
        for (TrainingClass tc : getAllClasses()) {
            if (tc.getClassId().equalsIgnoreCase(classId.trim())) {
                return tc;
            }
        }
        return null;
    }

    public TrainingClass addClass(String className, Discipline discipline, String instructorId,
                                  LocalDate date, LocalTime startTime, LocalTime endTime,
                                  String room, int capacity, double fee) {
        validateBasicFields(className, discipline, instructorId, date, startTime, endTime, room, capacity, fee);

        List<TrainingClass> all = getAllClasses();
        String newId = generateNextId(all);
        TrainingClass created = new TrainingClass(
                newId, className.trim(), discipline, instructorId.trim(),
                date, startTime, endTime, room.trim(), capacity, fee, ClassStatus.AVAILABLE
        );
        all.add(created);
        saveAll(all);
        return created;
    }

    public TrainingClass updateClass(String classId, String className, Discipline discipline,
                                     String instructorId, LocalDate date, LocalTime startTime,
                                     LocalTime endTime, String room, int capacity, double fee) {
        validateBasicFields(className, discipline, instructorId, date, startTime, endTime, room, capacity, fee);

        // Rule 1: Block all edits if any attendance record exists (even one ABSENT)
        if (new AttendanceService().hasAttendanceForClass(classId)) {
            throw new IllegalStateException(
                    "Cannot edit class " + classId + " because attendance has already been recorded."
            );
        }

        List<TrainingClass> all = getAllClasses();
        TrainingClass target = findInList(all, classId);
        if (target == null) {
            throw new IllegalArgumentException("Class not found: " + classId);
        }
        if (target.getStatus() == ClassStatus.CANCELLED) {
            throw new IllegalStateException("Cannot edit a cancelled class.");
        }

        // Rule 2: If active bookings exist, only className, room, or capacity may change
        int activeBookings = countActiveBookings(classId);
        if (activeBookings > 0) {
            boolean lockedFieldChanged =
                    !target.getDiscipline().equals(discipline)
                    || !target.getInstructorId().equals(instructorId.trim())
                    || !target.getDate().equals(date)
                    || !target.getStartTime().equals(startTime)
                    || !target.getEndTime().equals(endTime)
                    || Double.compare(target.getFee(), fee) != 0;

            if (lockedFieldChanged) {
                throw new IllegalStateException(
                        "Class " + classId + " has active bookings. Only class name, room, and capacity can be edited."
                );
            }
            if (capacity < activeBookings) {
                throw new IllegalArgumentException(
                        "Capacity (" + capacity + ") cannot be less than active bookings (" + activeBookings + ")."
                );
            }
        }

        target.setClassName(className.trim());
        target.setDiscipline(discipline);
        target.setInstructorId(instructorId.trim());
        target.setDate(date);
        target.setStartTime(startTime);
        target.setEndTime(endTime);
        target.setRoom(room.trim());
        target.setCapacity(capacity);
        target.setFee(fee);

        saveAll(all);
        return target;
    }

    public void cancelClass(String classId) {
        // Rule 1: Block cancellation if any attendance record exists
        if (new AttendanceService().hasAttendanceForClass(classId)) {
            throw new IllegalStateException(
                    "Cannot cancel class " + classId + " because attendance has already been recorded."
            );
        }

        List<TrainingClass> all = getAllClasses();
        TrainingClass target = findInList(all, classId);
        if (target == null) {
            throw new IllegalArgumentException("Class not found: " + classId);
        }
        if (target.getStatus() == ClassStatus.CANCELLED) {
            throw new IllegalStateException("Class " + classId + " is already cancelled.");
        }

        // Rule 3: Cancel all bookings first, then save class as CANCELLED
        new BookingService().cancelAllByClass(classId);
        target.setStatus(ClassStatus.CANCELLED);
        saveAll(all);
    }

    // --- Helper methods ---

    private int countActiveBookings(String classId) {
        // Replace with Person A's exact BookingService method name (e.g., countActiveByClass(classId))
        return new BookingService().countActiveByClass(classId);
    }

    private static TrainingClass findInList(List<TrainingClass> list, String classId) {
        for (TrainingClass tc : list) {
            if (tc.getClassId().equalsIgnoreCase(classId)) {
                return tc;
            }
        }
        return null;
    }

    private static void validateBasicFields(String className, Discipline discipline, String instructorId,
                                            LocalDate date, LocalTime startTime, LocalTime endTime,
                                            String room, int capacity, double fee) {
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        if (discipline == null) {
            throw new IllegalArgumentException("Discipline is required.");
        }
        if (instructorId == null || instructorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Instructor ID is required.");
        }
        if (date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Date, start time, and end time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        if (room == null || room.trim().isEmpty()) {
            throw new IllegalArgumentException("Room is required.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Fee cannot be negative.");
        }
    }

    private static String generateNextId(List<TrainingClass> all) {
        int max = 0;
        for (TrainingClass tc : all) {
            String id = tc.getClassId();
            if (id != null && id.startsWith("CLS")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(3)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("CLS%03d", max + 1);
    }

    private void saveAll(List<TrainingClass> classes) {
        try {
            if (FILE_PATH.getParent() != null) {
                Files.createDirectories(FILE_PATH.getParent());
            }
            List<String> lines = new ArrayList<>();
            for (TrainingClass tc : classes) {
                lines.add(tc.toFileLine());
            }
            Files.write(FILE_PATH, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write classes.txt", e);
        }
    }
}
