package group39.service;

import group39.model.ClassStatus;
import group39.model.Discipline;
import group39.model.TrainingClass;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import group39.util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Manages class schedules, conflict detection, booking protection, and cascading cancellations

public class ClassService {

    public static final String FILE = "classes.txt";
    public static final String HEADER =
            "classId|className|discipline|instructorId|date|startTime|endTime|room|capacity|fee|status";

    public ClassService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    public List<TrainingClass> getAllClasses() {
        List<TrainingClass> list = new ArrayList<>();
        for (String line : FileHandler.readLines(FILE)) {
            try {
                list.add(TrainingClass.fromFileLine(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("Skipping invalid classes.txt record: " + ex.getMessage());
            }
        }
        return list;
    }

    public TrainingClass findById(String classId) {
        if (Validator.isBlank(classId)) {
            return null;
        }
        String target = classId.trim();
        for (TrainingClass tc : getAllClasses()) {
            if (tc.getClassId().equalsIgnoreCase(target)) {
                return tc;
            }
        }
        return null;
    }

    public List<TrainingClass> getClassesByInstructor(String instructorId) {
        List<TrainingClass> result = new ArrayList<>();
        if (Validator.isBlank(instructorId)) {
            return result;
        }
        String target = instructorId.trim();
        for (TrainingClass tc : getAllClasses()) {
            if (tc.getInstructorId().equalsIgnoreCase(target)) {
                result.add(tc);
            }
        }
        return result;
    }

    public List<TrainingClass> getBookableClasses() {
        LocalDateTime now = DateUtil.now();
        List<TrainingClass> result = new ArrayList<>();
        for (TrainingClass tc : getAllClasses()) {
            if (tc.getStatus() != ClassStatus.AVAILABLE) {
                continue;
            }
            LocalDateTime startDateTime = LocalDateTime.of(tc.getDate(), tc.getStartTime());
            if (!startDateTime.isAfter(now)) {
                continue;
            }
            if (countActiveBookings(tc.getClassId()) < tc.getCapacity()) {
                result.add(tc);
            }
        }
        return result;
    }

    public TrainingClass addClass(String className, Discipline discipline, String instructorId,
                                  LocalDate date, LocalTime startTime, LocalTime endTime,
                                  String room, int capacity, double fee) {
        String cleanName = Validator.requireText("Class Name", className, 2, 100);
        String cleanInstructorId = Validator.requireText("Instructor ID", instructorId, 1, 20);
        String cleanRoom = Validator.requireText("Room", room, 1, 50);
        validateScheduleAndNumbers(discipline, date, startTime, endTime, capacity, fee);

        List<TrainingClass> all = getAllClasses();
        validateNoConflicts(all, null, cleanInstructorId, cleanRoom, date, startTime, endTime);

        String newId = IdGenerator.next(FILE, "CLS");
        TrainingClass created = new TrainingClass(
                newId, cleanName, discipline, cleanInstructorId,
                date, startTime, endTime, cleanRoom, capacity, fee, ClassStatus.AVAILABLE
        );
        FileHandler.appendLine(FILE, created.toFileLine());
        return created;
    }

    // Locks classes with attendance; restricts booked classes to name, room, and capacity >= active bookings
    
    public TrainingClass updateClass(String classId, String className, Discipline discipline,
                                     String instructorId, LocalDate date, LocalTime startTime,
                                     LocalTime endTime, String room, int capacity, double fee) {
        String cleanId = Validator.requireText("Class ID", classId, 1, 20);
        String cleanName = Validator.requireText("Class Name", className, 2, 100);
        String cleanInstructorId = Validator.requireText("Instructor ID", instructorId, 1, 20);
        String cleanRoom = Validator.requireText("Room", room, 1, 50);
        validateScheduleAndNumbers(discipline, date, startTime, endTime, capacity, fee);

        // Rule 1: Block all edits if any attendance record exists
        if (new AttendanceService().hasAttendanceForClass(cleanId)) {
            throw new IllegalStateException(
                    "Cannot edit class " + cleanId + " because attendance has already been recorded."
            );
        }

        List<TrainingClass> all = getAllClasses();
        TrainingClass target = findInList(all, cleanId);
        if (target == null) {
            throw new IllegalArgumentException("Class not found: " + cleanId);
        }
        if (target.getStatus() == ClassStatus.CANCELLED) {
            throw new IllegalStateException("Cannot edit a cancelled class.");
        }

        // Rule 2: If active bookings exist, only className, room, or capacity may change
        int activeBookings = countActiveBookings(cleanId);
        if (activeBookings > 0) {
            boolean lockedFieldChanged =
                    !target.getDiscipline().equals(discipline)
                    || !target.getInstructorId().equals(cleanInstructorId)
                    || !target.getDate().equals(date)
                    || !target.getStartTime().equals(startTime)
                    || !target.getEndTime().equals(endTime)
                    || Double.compare(target.getFee(), fee) != 0;

            if (lockedFieldChanged) {
                throw new IllegalStateException(
                        "Class " + cleanId + " has active bookings. Only class name, room, and capacity can be edited."
                );
            }
            if (capacity < activeBookings) {
                throw new IllegalArgumentException(
                        "Capacity (" + capacity + ") cannot be less than active bookings (" + activeBookings + ")."
                );
            }
        }

        // Rule 7: Check instructor and room schedule conflicts (excluding this class)
        validateNoConflicts(all, cleanId, cleanInstructorId, cleanRoom, date, startTime, endTime);

        target.setClassName(cleanName);
        target.setDiscipline(discipline);
        target.setInstructorId(cleanInstructorId);
        target.setDate(date);
        target.setStartTime(startTime);
        target.setEndTime(endTime);
        target.setRoom(cleanRoom);
        target.setCapacity(capacity);
        target.setFee(fee);

        saveAll(all);
        return target;
    }

    // Cancels the class, cascades cancellation to active bookings, and refunds paid bookings
    
    public void cancelClass(String classId) {
        String cleanId = Validator.requireText("Class ID", classId, 1, 20);

        // Rule 1: Block cancellation if any attendance record exists
        if (new AttendanceService().hasAttendanceForClass(cleanId)) {
            throw new IllegalStateException(
                    "Cannot cancel class " + cleanId + " because attendance has already been recorded."
            );
        }

        List<TrainingClass> all = getAllClasses();
        TrainingClass target = findInList(all, cleanId);
        if (target == null) {
            throw new IllegalArgumentException("Class not found: " + cleanId);
        }
        if (target.getStatus() == ClassStatus.CANCELLED) {
            throw new IllegalStateException("Class " + cleanId + " is already cancelled.");
        }

        // Rule 3: Cancel all bookings first, then save class as CANCELLED
        new BookingService().cancelAllByClass(cleanId);
        target.setStatus(ClassStatus.CANCELLED);
        saveAll(all);
    }

    // --- Helper methods ---

    private int countActiveBookings(String classId) {
        return new BookingService().countActiveBookings(classId);
    }

    private static TrainingClass findInList(List<TrainingClass> list, String classId) {
        for (TrainingClass tc : list) {
            if (tc.getClassId().equalsIgnoreCase(classId)) {
                return tc;
            }
        }
        return null;
    }

    private static void validateScheduleAndNumbers(Discipline discipline, LocalDate date,
                                                   LocalTime startTime, LocalTime endTime,
                                                   int capacity, double fee) {
        if (discipline == null) {
            throw new IllegalArgumentException("Discipline is required.");
        }
        if (date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Date, start time, and end time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        if (!LocalDateTime.of(date, startTime).isAfter(DateUtil.now())) {
            throw new IllegalArgumentException("Class start date and time must be in the future.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Fee cannot be negative.");
        }
    }

    // Rejects overlapping time slots on the same date for the same instructor or same room
    
    private static void validateNoConflicts(List<TrainingClass> all, String excludeClassId,
                                            String instructorId, String room,
                                            LocalDate date, LocalTime startTime, LocalTime endTime) {
        for (TrainingClass tc : all) {
            if (excludeClassId != null && tc.getClassId().equalsIgnoreCase(excludeClassId)) {
                continue;
            }
            if (tc.getStatus() == ClassStatus.CANCELLED) {
                continue;
            }
            if (!tc.getDate().equals(date)) {
                continue;
            }
            boolean overlaps = startTime.isBefore(tc.getEndTime()) && endTime.isAfter(tc.getStartTime());
            if (!overlaps) {
                continue;
            }
            if (tc.getInstructorId().equalsIgnoreCase(instructorId)) {
                throw new IllegalArgumentException(
                        "Instructor " + instructorId + " already has a class (" + tc.getClassId() + ") during this time."
                );
            }
            if (tc.getRoom().equalsIgnoreCase(room)) {
                throw new IllegalArgumentException(
                        "Room " + room + " is already booked by class " + tc.getClassId() + " during this time."
                );
            }
        }
    }

    // OOP: encapsulation - keeps direct file writes private so all updates pass validation first
    
    private void saveAll(List<TrainingClass> classes) {
        List<String> lines = new ArrayList<>();
        for (TrainingClass tc : classes) {
            lines.add(tc.toFileLine());
        }
        FileHandler.writeAll(FILE, HEADER, lines);
    }
}