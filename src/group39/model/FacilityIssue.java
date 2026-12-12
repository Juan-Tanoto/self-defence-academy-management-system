package group39.model;

import group39.util.DateUtil;
import java.time.LocalDate;

// OOP: inheritance & encapsulation - facility problem record stored in facility_issues.txt

public class FacilityIssue extends BaseRecord {
    private String reportedBy;
    private String location;
    private IssueCategory category;
    private String description;
    private IssuePriority priority;
    private IssueStatus status;
    private LocalDate reportedDate;
    private String updatedBy;
    private LocalDate updatedDate;
    private String resolutionNote;

    public FacilityIssue(String id, String reportedBy, String location, IssueCategory category,
                         String description, IssuePriority priority, IssueStatus status,
                         LocalDate reportedDate, String updatedBy, LocalDate updatedDate,
                         String resolutionNote) {
        super(id);
        this.reportedBy = clean(reportedBy);
        this.location = clean(location);
        this.category = category;
        this.description = clean(description);
        this.priority = priority;
        this.status = status;
        this.reportedDate = reportedDate;
        this.updatedBy = clean(updatedBy);
        this.updatedDate = updatedDate;
        this.resolutionNote = clean(resolutionNote);
    }

    // OOP: encapsulation - normalizes text input and converts "-" placeholders to empty strings
    
    private static String clean(String s) {
        if (s == null) return "";
        String t = s.trim();
        return "-".equals(t) ? "" : t;
    }

    private static String toCell(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }

    public String getIssueId() {
        return getId();
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = clean(reportedBy);
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = clean(location);
    }

    public IssueCategory getCategory() {
        return category;
    }

    public void setCategory(IssueCategory category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = clean(description);
    }

    public IssuePriority getPriority() {
        return priority;
    }

    public void setPriority(IssuePriority priority) {
        this.priority = priority;
    }

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(LocalDate reportedDate) {
        this.reportedDate = reportedDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = clean(updatedBy);
    }

    public LocalDate getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDate updatedDate) {
        this.updatedDate = updatedDate;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = clean(resolutionNote);
    }

    // OOP: polymorphism - serializes issue fields into 11 pipe-delimited columns
    
    @Override
    public String toFileLine() {
        return String.join("|",
                getId(),
                toCell(reportedBy),
                toCell(location),
                category.name(),
                toCell(description),
                priority.name(),
                status.name(),
                reportedDate == null ? "-" : DateUtil.formatDate(reportedDate),
                toCell(updatedBy),
                updatedDate == null ? "-" : DateUtil.formatDate(updatedDate),
                toCell(resolutionNote)
        );
    }

    public static FacilityIssue fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line cannot be null.");
        }
        String[] p = line.split("\\|", -1);
        if (p.length != 11) {
            throw new IllegalArgumentException("Invalid column count for FacilityIssue: " + line);
        }
        try {
            String id = p[0].trim();
            String reportedBy = clean(p[1]);
            String location = clean(p[2]);
            IssueCategory category = IssueCategory.valueOf(p[3].trim());
            String description = clean(p[4]);
            IssuePriority priority = IssuePriority.valueOf(p[5].trim());
            IssueStatus status = IssueStatus.valueOf(p[6].trim());
            LocalDate reportedDate = DateUtil.parseDate(p[7].trim());
            String updatedBy = clean(p[8]);
            LocalDate updatedDate = "-".equals(p[9].trim()) || p[9].trim().isEmpty()
                    ? null : DateUtil.parseDate(p[9].trim());
            String resolutionNote = clean(p[10]);

            return new FacilityIssue(id, reportedBy, location, category, description,
                    priority, status, reportedDate, updatedBy, updatedDate, resolutionNote);
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed FacilityIssue record: " + line, e);
        }
    }
}
