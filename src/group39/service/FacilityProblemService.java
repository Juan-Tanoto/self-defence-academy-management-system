/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.service;

/**
 *
 * @author User
 */
import group39.model.FacilityProblem;
import group39.model.ProblemStatus;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacilityProblemService {

    private static final Path FILE_PATH = Paths.get("data", "facility_problems.txt");

    public List<FacilityProblem> getAllProblems() {
        List<FacilityProblem> list = new ArrayList<>();
        if (!Files.exists(FILE_PATH)) {
            return list;
        }
        try {
            for (String line : Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    list.add(FacilityProblem.fromFileLine(trimmed));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read facility_problems.txt", e);
        }
        return list;
    }

    public FacilityProblem findById(String problemId) {
        if (problemId == null || problemId.trim().isEmpty()) {
            return null;
        }
        for (FacilityProblem fp : getAllProblems()) {
            if (fp.getProblemId().equalsIgnoreCase(problemId.trim())) {
                return fp;
            }
        }
        return null;
    }

    public List<FacilityProblem> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<FacilityProblem> results = new ArrayList<>();
        for (FacilityProblem fp : getAllProblems()) {
            if (kw.isEmpty()
                    || fp.getProblemId().toLowerCase().contains(kw)
                    || fp.getFacilityName().toLowerCase().contains(kw)
                    || fp.getDescription().toLowerCase().contains(kw)
                    || fp.getReportedBy().toLowerCase().contains(kw)
                    || fp.getStatus().name().toLowerCase().contains(kw)) {
                results.add(fp);
            }
        }
        return results;
    }

    public FacilityProblem addProblem(String facilityName, String description, String reportedBy) {
        validate(facilityName, description, reportedBy);

        List<FacilityProblem> all = getAllProblems();
        String newId = generateNextId(all);
        FacilityProblem created = new FacilityProblem(
                newId,
                facilityName.trim(),
                description.trim(),
                reportedBy.trim(),
                LocalDate.now(),
                ProblemStatus.OPEN
        );
        all.add(created);
        saveAll(all);
        return created;
    }

    public FacilityProblem updateProblem(String problemId, String facilityName,
                                         String description, ProblemStatus status) {
        if (facilityName == null || facilityName.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility name is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }

        List<FacilityProblem> all = getAllProblems();
        FacilityProblem target = null;
        for (FacilityProblem fp : all) {
            if (fp.getProblemId().equalsIgnoreCase(problemId)) {
                target = fp;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Facility problem not found: " + problemId);
        }

        target.setFacilityName(facilityName.trim());
        target.setDescription(description.trim());
        target.setStatus(status);
        saveAll(all);
        return target;
    }

    public void deleteProblem(String problemId) {
        List<FacilityProblem> all = getAllProblems();
        boolean removed = all.removeIf(fp -> fp.getProblemId().equalsIgnoreCase(problemId));
        if (!removed) {
            throw new IllegalArgumentException("Facility problem not found: " + problemId);
        }
        saveAll(all);
    }

    private static void validate(String facilityName, String description, String reportedBy) {
        if (facilityName == null || facilityName.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility name is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }
        if (reportedBy == null || reportedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter is required.");
        }
    }

    private static String generateNextId(List<FacilityProblem> all) {
        int max = 0;
        for (FacilityProblem fp : all) {
            String id = fp.getProblemId();
            if (id != null && id.startsWith("FPR")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(3)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("FPR%03d", max + 1);
    }

    private void saveAll(List<FacilityProblem> problems) {
        try {
            if (FILE_PATH.getParent() != null) {
                Files.createDirectories(FILE_PATH.getParent());
            }
            List<String> lines = new ArrayList<>();
            for (FacilityProblem fp : problems) {
                lines.add(fp.toFileLine());
            }
            Files.write(FILE_PATH, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write facility_problems.txt", e);
        }
    }
}
