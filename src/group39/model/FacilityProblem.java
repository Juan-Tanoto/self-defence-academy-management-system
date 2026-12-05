/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.model;

/**
 *
 * @author User
 */
import java.time.LocalDate;

public class FacilityProblem extends BaseRecord {

    private String facilityName;
    private String description;
    private String reportedBy;
    private LocalDate reportedDate;
    private ProblemStatus status;

    public FacilityProblem(String id, String facilityName, String description,
                           String reportedBy, LocalDate reportedDate, ProblemStatus status) {
        super(id);
        this.facilityName = facilityName;
        this.description = description;
        this.reportedBy = reportedBy;
        this.reportedDate = reportedDate;
        this.status = status;
    }

    public String getProblemId() { return getId(); }
    public String getFacilityName() { return facilityName; }
    public String getDescription() { return description; }
    public String getReportedBy() { return reportedBy; }
    public LocalDate getReportedDate() { return reportedDate; }
    public ProblemStatus getStatus() { return status; }

    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    public void setDescription(String description) { this.description = description; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public void setReportedDate(LocalDate reportedDate) { this.reportedDate = reportedDate; }
    public void setStatus(ProblemStatus status) { this.status = status; }

    @Override
    public String toFileLine() {
        return String.join("|",
                getId(),
                facilityName,
                description,
                reportedBy,
                reportedDate.toString(),
                status.name()
        );
    }

    public static FacilityProblem fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) {
            throw new IllegalArgumentException("Invalid FacilityProblem record: " + line);
        }
        return new FacilityProblem(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                LocalDate.parse(parts[4].trim()),
                ProblemStatus.valueOf(parts[5].trim())
        );
    }
}
