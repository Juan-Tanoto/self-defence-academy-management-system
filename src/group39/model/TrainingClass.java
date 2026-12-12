package group39.model;

import group39.util.DateUtil;
import group39.util.FormatUtil;
import java.time.LocalDate;
import java.time.LocalTime;

// OOP: inheritance & encapsulation - training class record stored in classes.txt

public class TrainingClass extends BaseRecord {

    private String className;
    private Discipline discipline;
    private String instructorId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String room;
    private int capacity;
    private double fee;
    private ClassStatus status;

    public TrainingClass(String id, String className, Discipline discipline,
                         String instructorId, LocalDate date, LocalTime startTime,
                         LocalTime endTime, String room, int capacity,
                         double fee, ClassStatus status) {
        super(id);
        this.className = className;
        this.discipline = discipline;
        this.instructorId = instructorId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.capacity = capacity;
        this.fee = fee;
        this.status = status;
    }

    public String getClassId() { return getId(); }
    public String getClassName() { return className; }
    public Discipline getDiscipline() { return discipline; }
    public String getInstructorId() { return instructorId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getRoom() { return room; }
    public int getCapacity() { return capacity; }
    public double getFee() { return fee; }
    public ClassStatus getStatus() { return status; }

    public void setClassName(String className) { this.className = className; }
    public void setDiscipline(Discipline discipline) { this.discipline = discipline; }
    public void setInstructorId(String instructorId) { this.instructorId = instructorId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public void setRoom(String room) { this.room = room; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setFee(double fee) { this.fee = fee; }
    public void setStatus(ClassStatus status) { this.status = status; }

    // OOP: polymorphism - serializes class fields into 11 pipe-delimited columns
    
    @Override
    public String toFileLine() {
        return String.join("|",
                getId(),
                className,
                discipline.name(),
                instructorId,
                DateUtil.formatDate(date),
                DateUtil.formatTime(startTime),
                DateUtil.formatTime(endTime),
                room,
                String.valueOf(capacity),
                FormatUtil.decimal(fee, 2),
                status.name()
        );
    }

    public static TrainingClass fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("TrainingClass record is required.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 11) {
            throw new IllegalArgumentException("TrainingClass record must contain 11 columns.");
        }
        try {
            return new TrainingClass(
                    parts[0].trim(),
                    parts[1].trim(),
                    Discipline.valueOf(parts[2].trim()),
                    parts[3].trim(),
                    DateUtil.parseDate(parts[4].trim()),
                    DateUtil.parseTime(parts[5].trim()),
                    DateUtil.parseTime(parts[6].trim()),
                    parts[7].trim(),
                    Integer.parseInt(parts[8].trim()),
                    Double.parseDouble(parts[9].trim()),
                    ClassStatus.valueOf(parts[10].trim())
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid TrainingClass record: " + ex.getMessage(), ex);
        }
    }
}