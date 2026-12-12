package group39.model;

import group39.gui.instructor.InstructorDashboard;
import group39.util.DateUtil;
import java.time.LocalDate;

public class Instructor extends Staff {
    private Discipline discipline;

    public Instructor(String id, String username, String password, String fullName,
                      String phone, String email, AccountStatus status, LocalDate createdDate,
                      Discipline discipline) {
        super(id, username, password, fullName, phone, email, status, createdDate);
        this.discipline = discipline;
    }

    public Discipline getDiscipline() { return discipline; }
    public void setDiscipline(Discipline discipline) { this.discipline = discipline; }
    @Override 
    public Role getRole() { return Role.INSTRUCTOR; }

    @Override 
    public void openDashboard() {
        new InstructorDashboard(this).setVisible(true);
    }

    @Override 
    public String toFileLine() {
        return String.join("|", getId(), getUsername(), getPassword(), getFullName(),
                getRole().name(), getPhone(), getEmail(), discipline.name(), getStatus().name(),
                DateUtil.formatDate(getCreatedDate()));
    }

    public static Instructor fromFileLine(String line) {
        String[] p = User.parseParts(line, Role.INSTRUCTOR);
        try {
            return new Instructor(p[0], p[1], p[2], p[3], p[5], p[6],
                    User.parseStatus(p[8]), User.parseCreatedDate(p[9]), Discipline.valueOf(p[7]));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid Instructor record: " + ex.getMessage(), ex);
        }
    }
}
