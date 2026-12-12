package group39.model;

import group39.gui.student.StudentDashboard;
import group39.util.DateUtil;
import java.time.LocalDate;

public class Student extends User {
    public Student(String id, String username, String password, String fullName,
                   String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id, username, password, fullName, phone, email, status, createdDate);
    }

    @Override 
    public Role getRole() { return Role.STUDENT; }

    @Override 
    public void openDashboard() {
        new StudentDashboard(this).setVisible(true);
    }

    @Override 
    public String toFileLine() {
        return String.join("|", getId(), getUsername(), getPassword(), getFullName(),
                getRole().name(), getPhone(), getEmail(), "-", getStatus().name(),
                DateUtil.formatDate(getCreatedDate()));
    }

    public static Student fromFileLine(String line) {
        String[] p = User.parseParts(line, Role.STUDENT);
        if (!"-".equals(p[7])) throw new IllegalArgumentException("Student discipline must be -.");
        return new Student(p[0], p[1], p[2], p[3], p[5], p[6],
                User.parseStatus(p[8]), User.parseCreatedDate(p[9]));
    }
}
