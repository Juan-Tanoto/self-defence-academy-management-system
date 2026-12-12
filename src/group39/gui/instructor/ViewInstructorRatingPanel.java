package group39.gui.instructor;

import group39.gui.common.BaseCrudPanel;
import group39.model.Instructor;
import group39.model.Rating;
import group39.service.RatingService;
import group39.util.DateUtil;
import group39.util.FormatUtil;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;

// Read-only screen displaying student ratings and average score for the logged-in instructor
public class ViewInstructorRatingPanel extends BaseCrudPanel {

    private final Instructor currentUser;
    private final RatingService ratingService = new RatingService();
    private final JLabel summaryLabel = new JLabel();

    public ViewInstructorRatingPanel(Instructor user) {
        super(
                "View Instructor Rating",
                new String[]{"Rating ID", "Student ID", "Class ID", "Score", "Comment", "Rating Date"},
                false, false, false
        );
        this.currentUser = user;

        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD, 13f));
        getFooterBar().add(summaryLabel);

        refresh();
    }

    // Loads instructor ratings and updates the footer average rating and total count
    @Override
    protected List<Object[]> loadRows(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String instructorId = currentUser != null ? currentUser.getId() : "";

        List<Rating> allRatings = ratingService.getRatingsByInstructor(instructorId);
        double average = ratingService.getAverageScore(instructorId);
        summaryLabel.setText(
                "Average Rating: " + FormatUtil.decimal(average, 2)
                + " / 5.00   |   Total Ratings: " + allRatings.size()
        );

        List<Object[]> rows = new ArrayList<>();
        for (Rating r : allRatings) {
            String commentText = r.getComment().isEmpty() ? "-" : r.getComment();
            String dateText = DateUtil.formatDate(r.getRatingDate());
            String scoreText = String.valueOf(r.getScore());

            boolean matches = kw.isEmpty()
                    || r.getRatingId().toLowerCase().contains(kw)
                    || r.getStudentId().toLowerCase().contains(kw)
                    || r.getClassId().toLowerCase().contains(kw)
                    || scoreText.contains(kw)
                    || commentText.toLowerCase().contains(kw)
                    || dateText.toLowerCase().contains(kw);

            if (matches) {
                rows.add(new Object[]{
                    r.getRatingId(),
                    r.getStudentId(),
                    r.getClassId(),
                    r.getScore(),
                    commentText,
                    dateText
                });
            }
        }
        return rows;
    }
}