package group39.service;

import group39.model.FacilityIssue;
import group39.model.IssueCategory;
import group39.model.IssuePriority;
import group39.model.IssueStatus;
import group39.model.User;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import group39.util.Validator;
import java.util.ArrayList;
import java.util.List;

// Manages facility issue reporting, validation, and enforced status lifecycle transitions

public class FacilityIssueService {
    public static final String FILE = "facility_issues.txt";
    public static final String HEADER = "issueId|reportedBy|location|category|description|priority|status|reportedDate|updatedBy|updatedDate|resolutionNote";

    private static final String LOCATION_PATTERN = "^[A-Za-z0-9 .,/'()&+-]+$";

    public FacilityIssueService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    public List<FacilityIssue> getAllIssues() {
        List<String> lines = FileHandler.readLines(FILE);
        List<FacilityIssue> result = new ArrayList<>();
        for (String line : lines) {
            try {
                result.add(FacilityIssue.fromFileLine(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("Skipping corrupted facility issue line: " + ex.getMessage());
            }
        }
        return result;
    }

    public FacilityIssue findById(String issueId) {
        if (issueId == null) return null;
        for (FacilityIssue issue : getAllIssues()) {
            if (issue.getId().equalsIgnoreCase(issueId.trim())) {
                return issue;
            }
        }
        return null;
    }

    public List<FacilityIssue> getIssuesByReporter(String instructorId) {
        List<FacilityIssue> result = new ArrayList<>();
        if (instructorId == null) return result;
        for (FacilityIssue issue : getAllIssues()) {
            if (issue.getReportedBy().equalsIgnoreCase(instructorId.trim())) {
                result.add(issue);
            }
        }
        return result;
    }

    public FacilityIssue reportIssue(String reportedBy, String location, IssueCategory category,
                                     String description, IssuePriority priority) {
        if (Validator.isBlank(reportedBy)) {
            throw new IllegalArgumentException("Reporter ID is required.");
        }
        String validLocation = validateLocation(location);
        if (category == null) {
            throw new IllegalArgumentException("Issue Category is required.");
        }
        String validDesc = Validator.requireText("Description", description, 5, 200);
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        String id = IdGenerator.next(FILE, "ISS");
        FacilityIssue issue = new FacilityIssue(
                id,
                reportedBy.trim(),
                validLocation,
                category,
                validDesc,
                priority,
                IssueStatus.OPEN,
                DateUtil.today(),
                "",
                null,
                ""
        );

        FileHandler.appendLine(FILE, issue.toFileLine());
        return issue;
    }

    // Instructors can only edit their own issues while status is still OPEN
    
    public void updateIssueByInstructor(String issueId, String instructorId, String location,
                                        IssueCategory category, String description, IssuePriority priority) {
        List<FacilityIssue> all = getAllIssues();
        FacilityIssue target = null;
        for (FacilityIssue issue : all) {
            if (issue.getId().equalsIgnoreCase(issueId)) {
                target = issue;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Facility issue not found.");
        }
        if (!target.getReportedBy().equalsIgnoreCase(instructorId)) {
            throw new IllegalArgumentException("You can only update issues that you reported.");
        }
        if (target.getStatus() != IssueStatus.OPEN) {
            throw new IllegalArgumentException("Only OPEN issues can be updated by the instructor.");
        }

        String validLocation = validateLocation(location);
        if (category == null) {
            throw new IllegalArgumentException("Issue Category is required.");
        }
        String validDesc = Validator.requireText("Description", description, 5, 200);
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        target.setLocation(validLocation);
        target.setCategory(category);
        target.setDescription(validDesc);
        target.setPriority(priority);

        saveAll(all);
    }

    // Instructors can only delete their own issues while status is still OPEN
    
    public void deleteIssueByInstructor(String issueId, String instructorId) {
        List<FacilityIssue> all = getAllIssues();
        FacilityIssue target = null;
        for (FacilityIssue issue : all) {
            if (issue.getId().equalsIgnoreCase(issueId)) {
                target = issue;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Facility issue not found.");
        }
        if (!target.getReportedBy().equalsIgnoreCase(instructorId)) {
            throw new IllegalArgumentException("You can only delete issues that you reported.");
        }
        if (target.getStatus() != IssueStatus.OPEN) {
            throw new IllegalArgumentException("Only OPEN issues can be deleted.");
        }

        all.remove(target);
        saveAll(all);
    }

    public void updateIssueStatusByOfficer(String issueId, String officerId,
                                           IssueStatus newStatus, String resolutionNote) {
        if (Validator.isBlank(officerId)) {
            throw new IllegalArgumentException("Facilities Officer ID is required.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status is required.");
        }
        // Instantiates UserService locally to verify an active Facilities Officer without circular dependencies
        User officer = new UserService().findById(officerId.trim());
            if (officer == null
            || !"FACILITIES_OFFICER".equalsIgnoreCase(String.valueOf(officer.getRole()))
            || !"ACTIVE".equalsIgnoreCase(String.valueOf(officer.getStatus()))) {
        throw new IllegalArgumentException("Only an active Facilities Officer can update issue status.");
           }

        List<FacilityIssue> all = getAllIssues();
        FacilityIssue target = null;
        for (FacilityIssue issue : all) {
            if (issue.getId().equalsIgnoreCase(issueId)) {
                target = issue;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Facility issue not found.");
        }
        // Enforces one-way lifecycle: OPEN -> IN_PROGRESS -> RESOLVED (no skipping, reverting, or reopening)
        IssueStatus current = target.getStatus();
        if (current == IssueStatus.OPEN && newStatus == IssueStatus.RESOLVED) {
            throw new IllegalArgumentException("Issue must be IN_PROGRESS before it can be marked RESOLVED.");
        }
        if (current == IssueStatus.RESOLVED && newStatus != IssueStatus.RESOLVED) {
            throw new IllegalArgumentException("A RESOLVED issue cannot be reopened.");
        }
        if (current == IssueStatus.IN_PROGRESS && newStatus == IssueStatus.OPEN) {
            throw new IllegalArgumentException("Cannot revert status from IN_PROGRESS back to OPEN.");
        }

        String validNote = "";
        if (newStatus == IssueStatus.RESOLVED) {
            validNote = Validator.requireText("Resolution Note", resolutionNote, 2, 200);
        } else if (!Validator.isBlank(resolutionNote)) {
            validNote = Validator.requireText("Resolution Note", resolutionNote, 2, 200);
        }

        target.setStatus(newStatus);
        target.setUpdatedBy(officerId.trim());
        target.setUpdatedDate(DateUtil.today());
        target.setResolutionNote(validNote);

        saveAll(all);
    }

    private String validateLocation(String location) {
        String s = Validator.requireText("Location", location, 2, 30);
        if (!s.matches(LOCATION_PATTERN)) {
            throw new IllegalArgumentException("Location contains invalid characters.");
        }
        return s;
    }

    private void saveAll(List<FacilityIssue> issues) {
        List<String> lines = new ArrayList<>();
        for (FacilityIssue issue : issues) {
            lines.add(issue.toFileLine());
        }
        FileHandler.writeAll(FILE, HEADER, lines);
    }
}
