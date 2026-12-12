package group39.model;

import group39.util.DateUtil;
import java.time.LocalDate;

// Abstract superclass for all user accounts in the system
public abstract class User extends BaseRecord {
    private String username;
    private String password;
    private String fullName;
    private String phone;
    private String email;
    private AccountStatus status;
    private LocalDate createdDate;

    protected User(String id, String username, String password, String fullName,
                   String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id);
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.createdDate = createdDate;
    }
    // Abstract methods implemented by each user subclass
    public abstract Role getRole();
    public abstract void openDashboard();

    // Converts a record from users.txt into the appropriate user object
    public static User fromFileLine(String line) {
        String[] parts = parseParts(line, null);
        Role role;
        try {
            role = Role.valueOf(parts[4]);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown user role: " + parts[4] + ".", ex);
        }
        switch (role) {
            case MANAGER: return Manager.fromFileLine(line);
            case ADMINISTRATOR: return Administrator.fromFileLine(line);
            case INSTRUCTOR: return Instructor.fromFileLine(line);
            case STUDENT: return Student.fromFileLine(line);
            case FACILITIES_OFFICER: return FacilitiesOfficer.fromFileLine(line);
            case ATTENDANCE_OFFICER: return AttendanceOfficer.fromFileLine(line);
            default: throw new IllegalArgumentException("Unsupported user role.");
        }
    }
    
    // Splits and validates the stored user record
    static String[] parseParts(String line, Role expectedRole) {
        if (line == null) throw new IllegalArgumentException("User record is required.");
        String[] parts = line.split("\\|", -1);
        if (parts.length != 10) throw new IllegalArgumentException("A user record must contain 10 columns.");
        if (expectedRole != null && !expectedRole.name().equals(parts[4])) {
            throw new IllegalArgumentException("Invalid " + expectedRole.getDisplayName() + " role.");
        }

        // Checks required fields while excluding the discipline field
        for (int i : new int[]{0, 1, 2, 3, 4, 5, 6, 8, 9}) {
            if (parts[i].trim().isEmpty()) throw new IllegalArgumentException("User record contains an empty required field.");
        }
        return parts;
    }

    static AccountStatus parseStatus(String value) {
        try {
            return AccountStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid account status.", ex);
        }
    }

    static LocalDate parseCreatedDate(String value) {
        return DateUtil.parseDate(value);
    }

    //Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public AccountStatus getStatus() { return status; }
    public LocalDate getCreatedDate() { return createdDate; }
    public String getUserId() { return getId(); }

    //Setters
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}
