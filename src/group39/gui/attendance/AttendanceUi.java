package group39.gui.attendance;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import javax.swing.JPanel;
import javax.swing.JTable;
import group39.model.AccountStatus;
import group39.model.TrainingClass;
import group39.model.User;
import group39.util.DateUtil;
import group39.util.Validator;

/**
 * Small helpers shared by B's screens: text labels (team agreement section 12), date input checks
 * and the standard font.
 */
public final class AttendanceUi {

    /** " - " with an en dash, written as a unicode escape so the source file is encoding-safe. */
    static final String SEP = " – ";

    private static final Font NORMAL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);

    private AttendanceUi() {
    }

    /**
     * Gives the component and everything inside it the team's standard font:
     * size 20 bold for titles (any text that is already 20 or bigger), size 14 for everything else.
     * Only B's screens call this method.
     */
    public static void applyStandardFont(Container root) {
        applyFontTo(root);
    }

    // Recursive: sets the font of one component, then does the same for each component inside it
    private static void applyFontTo(Component component) {
        Font previous = component.getFont();
        if (previous != null && previous.getSize() >= 20) {
            component.setFont(TITLE_FONT);
        } else {
            component.setFont(NORMAL_FONT);
        }
        if (component instanceof JTable) {
            JTable table = (JTable) component;
            table.getTableHeader().setFont(NORMAL_FONT);
        }
        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyFontTo(child);
            }
        }
    }

    /**
     * Adds our own filters UNDER the filter bar of BaseCrudPanel (C).
     * The base class already put the search box and the Search/Reset buttons in that bar,
     * so they are moved to the first row instead of being covered by our filters.
     */
    public static void addUnderFilterBar(JPanel filterBar, Component filters) {
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        for (Component existing : filterBar.getComponents()) {
            firstRow.add(existing);   // adding a component to another panel moves it there
        }
        filterBar.setLayout(new BorderLayout(0, 4));
        filterBar.add(firstRow, BorderLayout.NORTH);
        filterBar.add(filters, BorderLayout.CENTER);
    }

    /**
     * Adds our own text (counts or totals) on the LEFT of the footer bar of BaseCrudPanel (C).
     * The base class already put the Add/Update/Delete buttons in that bar, so they stay on the right.
     */
    public static void addToFooterBar(JPanel footerBar, Component info) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        for (Component existing : footerBar.getComponents()) {
            buttons.add(existing);
        }
        footerBar.setLayout(new BorderLayout(8, 0));
        footerBar.add(info, BorderLayout.CENTER);
        footerBar.add(buttons, BorderLayout.EAST);
    }

    /** "CLS001 - Karate Beginner - 2026-11-03 18:00" */
    static String classLabel(TrainingClass trainingClass) {
        return trainingClass.getClassId() + SEP + trainingClass.getClassName() + SEP
                + DateUtil.formatDate(trainingClass.getDate()) + " " + DateUtil.formatTime(trainingClass.getStartTime());
    }

    /** "CLS001 - Karate Beginner - 2026-11-03 18:00 - Dojo A" */
    static String classLabelWithRoom(TrainingClass trainingClass) {
        return classLabel(trainingClass) + SEP + trainingClass.getRoom();
    }

    /** "STU001 - Ali Hassan", with " (Inactive)" added for soft-deleted users. */
    static String userLabel(User user) {
        String label = user.getId() + SEP + user.getFullName();
        if (user.getStatus() == AccountStatus.INACTIVE) {
            return label + " (Inactive)";
        }
        return label;
    }

    /** Screens show "-" for empty values. */
    static String orDash(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "-";
        }
        return text;
    }

    /** Empty text means "no limit" (null); otherwise the text must be a valid yyyy-MM-dd date. */
    static LocalDate parseOptionalDate(String text, String label) {
        if (Validator.isBlank(text)) {
            return null;
        }
        if (!Validator.isValidDate(text.trim())) {
            throw new IllegalArgumentException(label + " date must be a valid date in yyyy-MM-dd format.");
        }
        return DateUtil.parseDate(text.trim());
    }

    static void checkRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("From date must not be after To date.");
        }
    }
}
