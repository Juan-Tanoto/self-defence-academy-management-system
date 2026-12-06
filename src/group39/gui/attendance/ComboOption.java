package group39.gui.attendance;

import javax.swing.JComboBox;

/**
 * One item of a JComboBox: a value (for example "STU001") plus the label shown to the user
 * (for example "STU001 - Ali Hassan"). A null value means "All".
 */
public final class ComboOption {

    private final String value;
    private final String label;

    public ComboOption(String value, String label) {
        this.value = value;
        this.label = label;
    }

    /** The "All" item, placed first in a filter combo box. */
    public static ComboOption all() {
        return new ComboOption(null, "All");
    }

    public String getValue() {
        return value;
    }

    /** JComboBox shows the text returned by toString(). */
    @Override
    public String toString() {
        return label;
    }

    /** Value of the selected item, or null when nothing or "All" is selected. */
    public static String selectedValue(JComboBox<ComboOption> combo) {
        int index = combo.getSelectedIndex();
        if (index < 0) {
            return null;
        }
        return combo.getItemAt(index).getValue();
    }
}
