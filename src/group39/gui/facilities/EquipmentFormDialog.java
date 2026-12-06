package group39.gui.facilities;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import group39.gui.attendance.AttendanceUi;
import group39.gui.common.Dialogs;
import group39.model.Equipment;
import group39.model.EquipmentCategory;
import group39.model.EquipmentCondition;
import group39.service.EquipmentService;
import group39.util.Validator;

/**
 * Modal form for adding or updating one equipment item. "Last Updated" is filled in automatically.
 * The dialog stays open when saving fails, so the officer can fix the input.
 */
public final class EquipmentFormDialog extends JDialog {

    private static final Font FONT = new Font("SansSerif", Font.PLAIN, 14);

    private final JTextField nameField = new JTextField(24);
    private final JComboBox<EquipmentCategory> categoryCombo = new JComboBox<>(EquipmentCategory.values());
    private final JTextField quantityField = new JTextField(8);
    private final JTextField minStockField = new JTextField(8);
    private final JComboBox<EquipmentCondition> conditionCombo = new JComboBox<>(EquipmentCondition.values());
    private final JTextField locationField = new JTextField(20);
    private final Equipment existing;   // null = Add, otherwise the item being updated
    private boolean saved;

    private EquipmentFormDialog(Window owner, String title, Equipment existing) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Start values: empty for Add, the saved values for Update
        if (existing == null) {
            categoryCombo.setSelectedIndex(-1);   // must be chosen explicitly
            conditionCombo.setSelectedItem(EquipmentCondition.GOOD);
        } else {
            nameField.setText(existing.getName());
            categoryCombo.setSelectedItem(existing.getCategory());
            quantityField.setText(String.valueOf(existing.getQuantity()));
            minStockField.setText(String.valueOf(existing.getMinStock()));
            conditionCombo.setSelectedItem(existing.getCondition());
            locationField.setText(existing.getLocation());
        }

        // Form fields (the Equipment ID row is shown only when updating)
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.anchor = GridBagConstraints.WEST;
        int row = 0;
        if (existing != null) {
            addRow(form, constraints, row, "Equipment ID:", new JLabel(existing.getId()));
            row++;
        }
        addRow(form, constraints, row, "Name (2-50):", nameField);
        row++;
        addRow(form, constraints, row, "Category:", categoryCombo);
        row++;
        addRow(form, constraints, row, "Quantity:", quantityField);
        row++;
        addRow(form, constraints, row, "Min Stock:", minStockField);
        row++;
        addRow(form, constraints, row, "Condition:", conditionCombo);
        row++;
        addRow(form, constraints, row, "Location (2-30):", locationField);

        // Buttons
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> onSave());
        cancelButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);
        AttendanceUi.applyStandardFont(this);
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Shows the dialog and waits until it is closed.
     *
     * @param existing null for Add, the item to edit for Update
     * @return true when the service saved the equipment successfully
     */
    public static boolean open(Component parent, String title, Equipment existing) {
        Window owner = null;
        if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        EquipmentFormDialog dialog = new EquipmentFormDialog(owner, title, existing);
        dialog.setVisible(true);
        return dialog.saved;
    }

    /** Parses a whole number 0-99999 typed by the user; throws a ready-to-show message otherwise. */
    static int parseAmount(String text, String label) {
        String value = "";
        if (text != null) {
            value = text.trim();
        }
        if (Validator.isBlank(value)) {
            throw new IllegalArgumentException(label + " is required.");
        }
        if (!Validator.isInteger(value) || value.length() > 5) {
            throw new IllegalArgumentException(label + " must be a whole number between 0 and "
                    + EquipmentService.MAX_AMOUNT + ".");
        }
        return Integer.parseInt(value);
    }

    private void onSave() {
        try {
            String name = EquipmentService.validateName(nameField.getText());
            EquipmentCategory category = (EquipmentCategory) categoryCombo.getSelectedItem();
            if (category == null) {
                throw new IllegalArgumentException("Category is required.");
            }
            int quantity = parseAmount(quantityField.getText(), "Quantity");
            int minStock = parseAmount(minStockField.getText(), "Min stock");
            EquipmentCondition condition = (EquipmentCondition) conditionCombo.getSelectedItem();
            if (condition == null) {
                throw new IllegalArgumentException("Condition is required.");
            }
            String location = EquipmentService.validateLocation(locationField.getText());

            EquipmentService service = new EquipmentService();
            if (existing == null) {
                service.add(name, category, quantity, minStock, condition, location);
            } else {
                service.update(existing.getEquipmentId(), name, category, quantity, minStock, condition, location);
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    /** One form row: the label in column 0 and the input in column 1. */
    private static void addRow(JPanel form, GridBagConstraints constraints, int row, String label, Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(FONT);
        form.add(labelComponent, constraints);
        constraints.gridx = 1;
        field.setFont(FONT);
        form.add(field, constraints);
    }
}
