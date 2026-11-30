package group39.model;

import group39.gui.manager.ManagerDashboard;
import group39.util.DateUtil;
import java.time.LocalDate;

public class Manager extends Staff {
    public Manager(String id, String username, String password, String fullName,
                   String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id, username, password, fullName, phone, email, status, createdDate);
    }

    @Override public Role getRole() { return Role.MANAGER; }

    @Override public void openDashboard() {
        new ManagerDashboard(this).setVisible(true);
    }

    @Override public String toFileLine() {
        return String.join("|", getId(), getUsername(), getPassword(), getFullName(),
                getRole().name(), getPhone(), getEmail(), "-", getStatus().name(),
                DateUtil.formatDate(getCreatedDate()));
    }

    public static Manager fromFileLine(String line) {
        String[] p = User.parseParts(line, Role.MANAGER);
        if (!"-".equals(p[7])) throw new IllegalArgumentException("Manager discipline must be -.");
        return new Manager(p[0], p[1], p[2], p[3], p[5], p[6],
                User.parseStatus(p[8]), User.parseCreatedDate(p[9]));
    }
}
