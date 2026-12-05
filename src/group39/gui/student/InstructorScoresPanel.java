package group39.gui.student;

import group39.model.Role;
import group39.model.User;
import group39.service.RatingService;
import group39.service.UserService;
import group39.util.FormatUtil;
import java.util.ArrayList;
import java.util.List;

final class InstructorScoresPanel extends StudentTable {
    InstructorScoresPanel() {
        super("Instructor scores", "Instructor ID", "Name", "Average score (out of 5)", "Ratings");
        refresh();
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        RatingService ratings = new RatingService();
        for (User instructor : new UserService().findByRole(Role.INSTRUCTOR)) {
            int count = ratings.getRatingsByInstructor(instructor.getId()).size();
            Object[] row = {instructor.getId(), instructor.getFullName(), count == 0 ? "-"
                    : FormatUtil.decimal(ratings.getAverageScore(instructor.getId()), 2), count};
            if (matches(row, keyword)) rows.add(row);
        }
        return rows;
    }
}
