package group39.gui.student;

import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.TrainingClass;
import group39.model.User;
import group39.service.ClassService;
import group39.service.UserService;
import group39.util.FormatUtil;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

abstract class StudentTable extends BaseCrudPanel {
    protected StudentTable(String title, String... columns) {
        super(title, columns, false, false, false);
    }

    final void reload() { refresh(); }

    protected void action(String label, Runnable operation) {
        JButton button = new JButton(label);
        getFooterBar().add(button);
        button.addActionListener(event -> {
            try {
                operation.run();
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            } catch (RuntimeException ex) {
                Dialogs.error(this, "Unable to complete the operation: " + ex.getMessage());
            }
        });
    }

    protected String selected() {
        String id = getSelectedId();
        if (id == null) throw new IllegalArgumentException("Select a row first.");
        return id;
    }

    protected boolean matches(Object[] row, String keyword) {
        String search = keyword.toLowerCase(Locale.ROOT);
        return Arrays.stream(row).anyMatch(value -> String.valueOf(value).toLowerCase(Locale.ROOT).contains(search));
    }

    protected String classLabel(String id) {
        TrainingClass training = new ClassService().findById(id);
        return training == null ? id : id + " - " + training.getClassName();
    }

    protected String userLabel(String id) {
        User user = new UserService().findById(id);
        return user == null ? id : id + " - " + user.getFullName();
    }

    protected record Choice(String id, String label) {
        @Override public String toString() { return label; }
    }

    protected Choice choice(TrainingClass c) {
        return new Choice(c.getId(), c.getId() + " - " + c.getClassName() + " - " + c.getDate()
                + " " + c.getStartTime() + " - " + FormatUtil.money(c.getFee()));
    }

    protected Choice choose(String title, String label, List<Choice> choices) {
        if (choices.isEmpty()) throw new IllegalArgumentException("No eligible options are available.");
        return (Choice) JOptionPane.showInputDialog(this, label, title, JOptionPane.QUESTION_MESSAGE,
                null, choices.toArray(), choices.get(0));
    }
}
