package group39.model;

import group39.gui.admin.AdministratorDashboard;
import group39.util.DateUtil;
import java.time.LocalDate;

public class Administrator extends Staff {
    public Administrator(String id, String username, String password, String fullName,
                         String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id, username, password, fullName, phone, email, status, createdDate);
    }

    @Override 
    public Role getRole() {
        return Role.ADMINISTRATOR; 
    }

    @Override 
    public void openDashboard() {
        new AdministratorDashboard(this).setVisible(true);
    }
    
    // Converts the administrator object into a text file record
    @Override 
    public String toFileLine() {
        return String.join("|", getId(), getUsername(), getPassword(), getFullName(),
                getRole().name(), getPhone(), getEmail(), "-", getStatus().name(),
                DateUtil.formatDate(getCreatedDate()));
    }

    // Reconstructs an administrator object from a stored record
    public static Administrator fromFileLine(String line) {
        String[] p = User.parseParts(line, Role.ADMINISTRATOR);
        if (!"-".equals(p[7])) throw new IllegalArgumentException("Administrator discipline must be -.");
        return new Administrator(p[0], p[1], p[2], p[3], p[5], p[6],
                User.parseStatus(p[8]), User.parseCreatedDate(p[9]));
    }
}
