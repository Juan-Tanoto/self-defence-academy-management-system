package group39.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import group39.model.AccountStatus;
import group39.model.AttendanceRecord;
import group39.model.AttendanceStatus;
import group39.model.Booking;
import group39.model.ClassStatus;
import group39.model.Role;
import group39.model.TrainingClass;
import group39.model.User;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import group39.util.Validator;

/**
 * Owner of attendance.txt (Person B). Stateless: every method reads the file again (no cache).
 * Other services (UserService, ClassService, BookingService) are created as LOCAL variables inside methods,
 * never in the constructor or in fields (team agreement section 18, avoids StackOverflowError).
 */
public class AttendanceService {

    public static final String FILE = "attendance.txt";
    public static final String HEADER = "attendanceId|classId|studentId|status|recordedBy|recordedDate|remarks";
    public static final String ID_PREFIX = "ATD";
    public static final int MAX_REMARKS_LENGTH = AttendanceRecord.MAX_REMARKS_LENGTH;

    public AttendanceService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    // =====================================================================
    // Reading and writing attendance.txt
    // =====================================================================

    /** All valid records; broken lines are skipped and reported to System.err. */
    public List<AttendanceRecord> getAllRecords() {
        List<AttendanceRecord> records = new ArrayList<>();
        for (String line : FileHandler.readLines(FILE)) {
            try {
                records.add(AttendanceRecord.fromFileLine(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("[AttendanceService] Skipped invalid line in " + FILE + ": " + line
                        + " (" + ex.getMessage() + ")");
            }
        }
        return records;
    }

    public AttendanceRecord findById(String attendanceId) {
        if (attendanceId == null) {
            return null;
        }
        String id = attendanceId.trim();
        for (AttendanceRecord record : getAllRecords()) {
            if (record.getId().equals(id)) {
                return record;
            }
        }
        return null;
    }

    public AttendanceRecord findByClassAndStudent(String classId, String studentId) {
        if (classId == null || studentId == null) {
            return null;
        }
        return findRecord(getAllRecords(), classId.trim(), studentId.trim());
    }

    private void saveAll(List<AttendanceRecord> records) {
        List<String> lines = new ArrayList<>();
        for (AttendanceRecord record : records) {
            lines.add(record.toFileLine());
        }
        FileHandler.writeAll(FILE, HEADER, lines);
    }

    // =====================================================================
    // Cross-role contract methods (team agreement section 10) - names are LOCKED
    // =====================================================================

    /** Used by C (rule #8 / #29): true if at least one attendance record exists for the class. */
    public boolean hasAttendanceForClass(String classId) {
        if (classId == null) {
            return false;
        }
        String id = classId.trim();
        for (AttendanceRecord record : getAllRecords()) {
            if (record.getClassId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** Used by A for the rating rule (#21): the student's status in the class, or null if not recorded. */
    public AttendanceStatus getStatus(String studentId, String classId) {
        AttendanceRecord record = findByClassAndStudent(classId, studentId);
        if (record == null) {
            return null;
        }
        return record.getStatus();
    }

    // =====================================================================
    // Manage Class Attendance
    // =====================================================================

    /** Team rule #19 plus the PDF: the class must have finished before attendance is taken. */
    public static boolean isRecordable(TrainingClass trainingClass, LocalDate today) {
        if (today == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.of(today, DateUtil.now().toLocalTime());
        return isRecordableAt(trainingClass, now);
    }

    /** True when the class is AVAILABLE and its end (date + end time) is not after the given time. */
    public static boolean isRecordableAt(TrainingClass trainingClass, LocalDateTime time) {
        if (trainingClass == null || time == null) {
            return false;
        }
        if (trainingClass.getStatus() != ClassStatus.AVAILABLE) {
            return false;
        }
        if (trainingClass.getDate() == null || trainingClass.getEndTime() == null) {
            return false;
        }
        LocalDateTime classEnd = LocalDateTime.of(trainingClass.getDate(), trainingClass.getEndTime());
        return !classEnd.isAfter(time);
    }

    /** Classes that can have attendance recorded, newest first. */
    public List<TrainingClass> getRecordableClasses() {
        LocalDate today = DateUtil.today();
        List<TrainingClass> result = new ArrayList<>();
        for (TrainingClass trainingClass : new ClassService().getAllClasses()) {
            if (isRecordable(trainingClass, today)) {
                result.add(trainingClass);
            }
        }
        // Sort: newest class first (by date, then by start time)
        for (int i = 0; i < result.size() - 1; i++) {
            for (int j = i + 1; j < result.size(); j++) {
                if (isOlderClass(result.get(i), result.get(j))) {
                    TrainingClass temporary = result.get(i);
                    result.set(i, result.get(j));
                    result.set(j, temporary);
                }
            }
        }
        return result;
    }

    /**
     * Students registered for the class (rule #18: active AND PAID booking), each with their attendance
     * record or null, sorted by name.
     */
    public List<RosterEntry> getRoster(String classId) {
        String id = requireValue(classId, "Class");
        if (new ClassService().findById(id) == null) {
            throw new IllegalArgumentException("Class " + id + " was not found.");
        }
        List<User> students = new UserService().findByRole(Role.STUDENT);
        List<AttendanceRecord> records = getAllRecords();
        List<RosterEntry> roster = new ArrayList<>();
        List<String> addedStudentIds = new ArrayList<>();
        for (Booking booking : new BookingService().getActivePaidBookingsByClass(id)) {
            String studentId = booking.getStudentId();
            if (!addedStudentIds.contains(studentId)) {
                addedStudentIds.add(studentId);
                AttendanceRecord record = findRecord(records, id, studentId);
                roster.add(new RosterEntry(studentId, nameOf(students, studentId), booking.getBookingId(), record));
            }
        }
        // Sort: by student name (A to Z, ignoring upper/lower case)
        for (int i = 0; i < roster.size() - 1; i++) {
            for (int j = i + 1; j < roster.size(); j++) {
                if (roster.get(i).getStudentName().compareToIgnoreCase(roster.get(j).getStudentName()) > 0) {
                    RosterEntry temporary = roster.get(i);
                    roster.set(i, roster.get(j));
                    roster.set(j, temporary);
                }
            }
        }
        return roster;
    }

    /**
     * Records the attendance of one student in one class (rules #18, #19, #20).
     *
     * @throws IllegalArgumentException with a ready-to-show English message when a rule is broken
     */
    public AttendanceRecord record(String classId, String studentId, AttendanceStatus status,
                                   String remarks, String officerId) {
        String cleanClassId = requireValue(classId, "Class");
        String cleanStudentId = requireValue(studentId, "Student");
        if (status == null) {
            throw new IllegalArgumentException("Attendance status is required.");
        }
        String officer = requireOfficer(officerId);

        TrainingClass trainingClass = new ClassService().findById(cleanClassId);
        if (trainingClass == null) {
            throw new IllegalArgumentException("Class " + cleanClassId + " was not found.");
        }
        if (trainingClass.getStatus() == ClassStatus.CANCELLED) {
            throw new IllegalArgumentException("Attendance cannot be recorded for a cancelled class.");
        }
        if (trainingClass.getDate().isAfter(DateUtil.today())) {
            throw new IllegalArgumentException("Attendance can only be recorded on or after the class date ("
                    + DateUtil.formatDate(trainingClass.getDate()) + ").");
        }
        if (!isRecordable(trainingClass, DateUtil.today())) {
            throw new IllegalArgumentException("Attendance can only be recorded after the class has ended.");
        }
        boolean onRoster = false;
        for (Booking booking : new BookingService().getActivePaidBookingsByClass(cleanClassId)) {
            if (booking.getStudentId().equals(cleanStudentId)) {
                onRoster = true;
                break;
            }
        }
        if (!onRoster) {
            throw new IllegalArgumentException("Student " + cleanStudentId
                    + " does not have an active, paid booking for class " + cleanClassId + ".");
        }
        List<AttendanceRecord> allRecords = getAllRecords();
        if (findRecord(allRecords, cleanClassId, cleanStudentId) != null) {
            throw new IllegalArgumentException(
                    "Attendance for this student in this class has already been recorded. Use Update instead.");
        }
        String cleanRemarks = validateRemarks(remarks);

        AttendanceRecord newRecord = new AttendanceRecord(IdGenerator.next(FILE, ID_PREFIX), cleanClassId,
                cleanStudentId, status, officer, DateUtil.today(), cleanRemarks);
        allRecords.add(newRecord);
        saveAll(allRecords);
        return newRecord;
    }

    /**
     * Corrects an existing record (rule #20: a correction is an update, never a new record).
     * recordedBy and recordedDate are set to the officer and the date of this latest correction.
     */
    public AttendanceRecord update(String attendanceId, AttendanceStatus status, String remarks, String officerId) {
        String id = requireValue(attendanceId, "Attendance ID");
        if (status == null) {
            throw new IllegalArgumentException("Attendance status is required.");
        }
        String officer = requireOfficer(officerId);
        String cleanRemarks = validateRemarks(remarks);

        List<AttendanceRecord> allRecords = getAllRecords();
        AttendanceRecord target = null;
        for (AttendanceRecord record : allRecords) {
            if (record.getId().equals(id)) {
                target = record;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Attendance record " + id + " was not found.");
        }
        TrainingClass trainingClass = new ClassService().findById(target.getClassId());
        if (!isRecordable(trainingClass, DateUtil.today())) {
            throw new IllegalArgumentException("Attendance can only be updated for a completed, available class.");
        }
        target.setStatus(status);
        target.setRemarks(cleanRemarks);
        target.setRecordedBy(officer);
        target.setRecordedDate(DateUtil.today());
        saveAll(allRecords);
        return target;
    }

    /**
     * Additional feature: records PRESENT for every student of the class that has no record yet.
     *
     * @return number of students marked
     */
    public int markAllUnrecordedAsPresent(String classId, String officerId) {
        requireOfficer(officerId);
        TrainingClass trainingClass = new ClassService().findById(requireValue(classId, "Class"));
        if (!isRecordable(trainingClass, DateUtil.today())) {
            throw new IllegalArgumentException("Attendance can only be recorded after the class has ended.");
        }
        int count = 0;
        for (RosterEntry entry : getRoster(classId)) {
            if (!entry.isRecorded()) {
                record(classId, entry.getStudentId(), AttendanceStatus.PRESENT, "", officerId);
                count++;
            }
        }
        return count;
    }

    // =====================================================================
    // Attendance Records (search)
    // =====================================================================

    /** Records joined with class and names, filtered with AND, newest class date first. */
    public List<AttendanceRow> search(AttendanceFilter filter) {
        if (filter == null) {
            filter = new AttendanceFilter();
        }
        checkRange(filter);
        List<TrainingClass> classes = new ClassService().getAllClasses();
        UserService userService = new UserService();
        List<User> users = userService.findByRole(Role.STUDENT);
        users.addAll(userService.findByRole(Role.INSTRUCTOR));
        String keyword = filter.getKeyword().toLowerCase(Locale.ROOT);

        List<AttendanceRow> rows = new ArrayList<>();
        for (AttendanceRecord record : getAllRecords()) {
            TrainingClass trainingClass = findClass(classes, record.getClassId());
            String instructorName = "";
            if (trainingClass != null) {
                instructorName = nameOf(users, trainingClass.getInstructorId());
            }
            AttendanceRow row = new AttendanceRow(record, trainingClass, nameOf(users, record.getStudentId()),
                    instructorName);
            if (matchesFilter(row, filter) && matchesKeyword(row, keyword)) {
                rows.add(row);
            }
        }
        // Sort: newest class date first, then class ID, then student name
        for (int i = 0; i < rows.size() - 1; i++) {
            for (int j = i + 1; j < rows.size(); j++) {
                if (isRowAfter(rows.get(i), rows.get(j))) {
                    AttendanceRow temporary = rows.get(i);
                    rows.set(i, rows.get(j));
                    rows.set(j, temporary);
                }
            }
        }
        return rows;
    }

    private static boolean matchesFilter(AttendanceRow row, AttendanceFilter filter) {
        AttendanceRecord record = row.getRecord();
        TrainingClass trainingClass = row.getTrainingClass();
        if (filter.getStudentId() != null && !filter.getStudentId().equals(record.getStudentId())) {
            return false;
        }
        if (filter.getClassId() != null && !filter.getClassId().equals(record.getClassId())) {
            return false;
        }
        if (filter.getInstructorId() != null) {
            if (trainingClass == null || !filter.getInstructorId().equals(trainingClass.getInstructorId())) {
                return false;
            }
        }
        if (filter.getDiscipline() != null) {
            if (trainingClass == null || trainingClass.getDiscipline() != filter.getDiscipline()) {
                return false;
            }
        }
        if (filter.getFrom() != null) {
            if (trainingClass == null || trainingClass.getDate().isBefore(filter.getFrom())) {
                return false;
            }
        }
        if (filter.getTo() != null) {
            if (trainingClass == null || trainingClass.getDate().isAfter(filter.getTo())) {
                return false;
            }
        }
        return true;
    }

    /** An empty keyword matches every row. */
    private static boolean matchesKeyword(AttendanceRow row, String keywordLower) {
        if (keywordLower.isEmpty()) {
            return true;
        }
        AttendanceRecord record = row.getRecord();
        return containsKeyword(record.getAttendanceId(), keywordLower)
                || containsKeyword(record.getClassId(), keywordLower)
                || containsKeyword(record.getStudentId(), keywordLower)
                || containsKeyword(row.getStudentName(), keywordLower)
                || containsKeyword(row.getInstructorId(), keywordLower)
                || containsKeyword(row.getInstructorName(), keywordLower)
                || containsKeyword(row.getClassName(), keywordLower)
                || containsKeyword(record.getStatus().name(), keywordLower)
                || containsKeyword(record.getRecordedBy(), keywordLower);
    }

    // =====================================================================
    // Attendance Report (summaries)
    // =====================================================================

    /** One row per student with at least one record matching the filter, sorted by name. */
    public List<AttendanceSummary> summarizeByStudent(AttendanceFilter filter) {
        if (filter == null) {
            filter = new AttendanceFilter();
        }
        String keyword = filter.getKeyword().toLowerCase(Locale.ROOT);

        List<AttendanceRow> rows = search(filter.copyWithoutKeyword());
        List<String> countedStudentIds = new ArrayList<>();
        List<AttendanceSummary> result = new ArrayList<>();
        for (AttendanceRow row : rows) {
            String studentId = row.getRecord().getStudentId();
            if (countedStudentIds.contains(studentId)) {
                continue;
            }
            countedStudentIds.add(studentId);
            if (!keyword.isEmpty() && !containsKeyword(studentId, keyword)
                    && !containsKeyword(row.getStudentName(), keyword)) {
                continue;
            }
            int present = 0;
            int late = 0;
            int absent = 0;
            for (AttendanceRow otherRow : rows) {
                if (otherRow.getRecord().getStudentId().equals(studentId)) {
                    AttendanceStatus status = otherRow.getRecord().getStatus();
                    if (status == AttendanceStatus.PRESENT) {
                        present++;
                    } else if (status == AttendanceStatus.LATE) {
                        late++;
                    } else {
                        absent++;
                    }
                }
            }
            result.add(AttendanceSummary.forStudent(studentId, row.getStudentName(), present, late, absent));
        }
        // Sort: by student name (A to Z, ignoring upper/lower case)
        for (int i = 0; i < result.size() - 1; i++) {
            for (int j = i + 1; j < result.size(); j++) {
                if (result.get(i).getName().compareToIgnoreCase(result.get(j).getName()) > 0) {
                    AttendanceSummary temporary = result.get(i);
                    result.set(i, result.get(j));
                    result.set(j, temporary);
                }
            }
        }
        return result;
    }

    /**
     * One row per recordable class (AVAILABLE and already finished) matching the filter, INCLUDING classes
     * with no record yet. The studentId criterion is ignored here (the report has no student filter for classes).
     * The order is the same as getRecordableClasses(): newest class first.
     */
    public List<AttendanceSummary> summarizeByClass(AttendanceFilter filter) {
        if (filter == null) {
            filter = new AttendanceFilter();
        }
        checkRange(filter);
        String keyword = filter.getKeyword().toLowerCase(Locale.ROOT);
        List<User> instructors = new UserService().findByRole(Role.INSTRUCTOR);
        List<AttendanceRecord> records = getAllRecords();

        BookingService bookingService = new BookingService();
        List<AttendanceSummary> result = new ArrayList<>();
        for (TrainingClass trainingClass : getRecordableClasses()) {
            if (filter.getClassId() != null && !filter.getClassId().equals(trainingClass.getClassId())) {
                continue;
            }
            if (filter.getInstructorId() != null && !filter.getInstructorId().equals(trainingClass.getInstructorId())) {
                continue;
            }
            if (filter.getDiscipline() != null && filter.getDiscipline() != trainingClass.getDiscipline()) {
                continue;
            }
            if (filter.getFrom() != null && trainingClass.getDate().isBefore(filter.getFrom())) {
                continue;
            }
            if (filter.getTo() != null && trainingClass.getDate().isAfter(filter.getTo())) {
                continue;
            }
            String instructorName = nameOf(instructors, trainingClass.getInstructorId());
            if (!keyword.isEmpty()
                    && !containsKeyword(trainingClass.getClassId(), keyword)
                    && !containsKeyword(trainingClass.getClassName(), keyword)
                    && !containsKeyword(trainingClass.getInstructorId(), keyword)
                    && !containsKeyword(instructorName, keyword)
                    && !containsKeyword(trainingClass.getDiscipline().name(), keyword)
                    && !containsKeyword(trainingClass.getRoom(), keyword)) {
                continue;
            }
            // Students on the roster (each student counted once)
            List<String> rosterStudentIds = new ArrayList<>();
            for (Booking booking : bookingService.getActivePaidBookingsByClass(trainingClass.getClassId())) {
                if (!rosterStudentIds.contains(booking.getStudentId())) {
                    rosterStudentIds.add(booking.getStudentId());
                }
            }
            int notRecorded = 0;
            for (String studentId : rosterStudentIds) {
                if (findRecord(records, trainingClass.getClassId(), studentId) == null) {
                    notRecorded++;
                }
            }
            int present = 0;
            int late = 0;
            int absent = 0;
            for (AttendanceRecord record : records) {
                if (!record.getClassId().equals(trainingClass.getClassId())) {
                    continue;
                }
                if (record.getStatus() == AttendanceStatus.PRESENT) {
                    present++;
                } else if (record.getStatus() == AttendanceStatus.LATE) {
                    late++;
                } else {
                    absent++;
                }
            }
            result.add(AttendanceSummary.forClass(trainingClass.getClassId(), trainingClass.getClassName(),
                    trainingClass.getDate(), instructorName, rosterStudentIds.size(), notRecorded,
                    present, late, absent));
        }
        return result;
    }

    // =====================================================================
    // Validation
    // =====================================================================

    /** Validates optional remarks: may be empty, max 100 characters, one line, no '|'. Returns the trimmed text. */
    public static String validateRemarks(String remarks) {
        if (Validator.isBlank(remarks)) {
            return "";
        }
        String value = remarks.trim();
        if (Validator.hasPipe(value)) {
            throw new IllegalArgumentException("Remarks must not contain the '|' character.");
        }
        if (value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Remarks must be on one line.");
        }
        if (value.length() > MAX_REMARKS_LENGTH) {
            throw new IllegalArgumentException("Remarks must be at most " + MAX_REMARKS_LENGTH + " characters.");
        }
        return value;
    }

    private static String requireValue(String value, String label) {
        String text = Validator.requireText(label, value, 1, 50);
        if (text.contains("\n") || text.contains("\r") || text.equals("-")) {
            throw new IllegalArgumentException(label + " must be a valid ID on one line.");
        }
        return text;
    }

    /** The officer ID must belong to an ACTIVE Attendance Officer. */
    private static String requireOfficer(String officerId) {
        String id = requireValue(officerId, "Recorded by");
        User officer = new UserService().findById(id);
        if (officer == null || officer.getRole() != Role.ATTENDANCE_OFFICER
                || officer.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Recorded by must be an active Attendance Officer.");
        }
        return id;
    }

    private static void checkRange(AttendanceFilter filter) {
        if (filter.getFrom() != null && filter.getTo() != null && filter.getFrom().isAfter(filter.getTo())) {
            throw new IllegalArgumentException("From date must not be after To date.");
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private static AttendanceRecord findRecord(List<AttendanceRecord> records, String classId, String studentId) {
        for (AttendanceRecord record : records) {
            if (record.getClassId().equals(classId) && record.getStudentId().equals(studentId)) {
                return record;
            }
        }
        return null;
    }

    private static TrainingClass findClass(List<TrainingClass> classes, String classId) {
        for (TrainingClass trainingClass : classes) {
            if (trainingClass.getClassId().equals(classId)) {
                return trainingClass;
            }
        }
        return null;
    }

    /** The list includes inactive users, so old records still show their names. */
    private static String nameOf(List<User> users, String userId) {
        for (User user : users) {
            if (user.getId().equals(userId)) {
                return user.getFullName();
            }
        }
        return "Unknown";
    }

    /** True when the first class is older than the second one (earlier date, or same date and earlier start). */
    private static boolean isOlderClass(TrainingClass first, TrainingClass second) {
        if (first.getDate().equals(second.getDate())) {
            return first.getStartTime().isBefore(second.getStartTime());
        }
        return first.getDate().isBefore(second.getDate());
    }

    /** True when the first row must be shown AFTER the second row in the Attendance Records table. */
    private static boolean isRowAfter(AttendanceRow first, AttendanceRow second) {
        LocalDate firstDate = first.getClassDate();
        LocalDate secondDate = second.getClassDate();
        // rows without a class date go to the bottom
        if (firstDate == null && secondDate != null) {
            return true;
        }
        if (firstDate != null && secondDate == null) {
            return false;
        }
        // newest class date first
        if (firstDate != null && !firstDate.equals(secondDate)) {
            return firstDate.isBefore(secondDate);
        }
        // same date: class ID, then student name
        int classOrder = first.getRecord().getClassId().compareTo(second.getRecord().getClassId());
        if (classOrder != 0) {
            return classOrder > 0;
        }
        return first.getStudentName().compareToIgnoreCase(second.getStudentName()) > 0;
    }

    /** True when the value contains the keyword (the keyword must already be lower case). */
    private static boolean containsKeyword(String value, String keywordLower) {
        if (value == null) {
            return false;
        }
        return value.toLowerCase(Locale.ROOT).contains(keywordLower);
    }
}
