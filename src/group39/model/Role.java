package group39.model;

// Defines the available user roles and their display names
public enum Role {
    MANAGER("Manager"),
    ADMINISTRATOR("Administrator"),
    INSTRUCTOR("Instructor"),
    STUDENT("Student"),
    FACILITIES_OFFICER("Facilities Officer"),
    ATTENDANCE_OFFICER("Attendance Officer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
