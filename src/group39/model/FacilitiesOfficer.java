package group39.model;

import group39.gui.facilities.FacilitiesOfficerDashboard;
import group39.util.DateUtil;
import java.time.LocalDate;
import group39.gui.facilities.FacilitiesOfficerDashboard;

public class FacilitiesOfficer extends Staff {
    public FacilitiesOfficer(String id, String username, String password, String fullName,
                             String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id, username, password, fullName, phone, email, status, createdDate);
    }

    @Override 
    public Role getRole() { return Role.FACILITIES_OFFICER; }

    @Override 
    public void openDashboard() {
        new FacilitiesOfficerDashboard(this).setVisible(true);
    }

    @Override 
    public String toFileLine() {
        return String.join("|", getId(), getUsername(), getPassword(), getFullName(),
                getRole().name(), getPhone(), getEmail(), "-", getStatus().name(),
                DateUtil.formatDate(getCreatedDate()));
    }

    public static FacilitiesOfficer fromFileLine(String line) {
        String[] p = User.parseParts(line, Role.FACILITIES_OFFICER);
        if (!"-".equals(p[7])) throw new IllegalArgumentException("Facilities Officer discipline must be -.");
        return new FacilitiesOfficer(p[0], p[1], p[2], p[3], p[5], p[6],
                User.parseStatus(p[8]), User.parseCreatedDate(p[9]));
    }
}
