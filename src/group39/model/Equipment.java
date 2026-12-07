package group39.model;

import java.time.LocalDate;
import group39.util.DateUtil;
import group39.util.Validator;

/**
 * One line of equipment.txt.
 * Columns: equipmentId|name|category|quantity|minStock|condition|location|lastUpdated
 */
// OOP: inheritance - Equipment is a BaseRecord
public class Equipment extends BaseRecord {

    public static final int COLUMN_COUNT = 8;

    // OOP: encapsulation - private fields; every change goes through a validating setter
    private String name;
    private EquipmentCategory category;
    private int quantity;
    private int minStock;
    private EquipmentCondition condition;
    private String location;
    private LocalDate lastUpdated;

    public Equipment(String id, String name, EquipmentCategory category, int quantity, int minStock,
                     EquipmentCondition condition, String location, LocalDate lastUpdated) {
        super(requireText(id, "Equipment ID"));
        setName(name);
        setCategory(category);
        setQuantity(quantity);
        setMinStock(minStock);
        setCondition(condition);
        setLocation(location);
        setLastUpdated(lastUpdated);
    }

    // ----- getters -----

    public String getEquipmentId() {
        return getId();
    }

    public String getName() {
        return name;
    }

    public EquipmentCategory getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinStock() {
        return minStock;
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    // ----- calculated values -----

    /** Business rule #26: the stock is low when quantity is less than minStock. */
    public boolean isLowStock() {
        return quantity < minStock;
    }

    /** OUT when quantity is 0, LOW when quantity is less than minStock, otherwise OK. */
    public StockStatus getStockStatus() {
        if (quantity == 0) {
            return StockStatus.OUT;
        }
        if (isLowStock()) {
            return StockStatus.LOW;
        }
        return StockStatus.OK;
    }

    // ----- setters with validation -----

    public final void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public final void setCategory(EquipmentCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category;
    }

    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative.");
        }
        this.quantity = quantity;
    }

    public final void setMinStock(int minStock) {
        if (minStock < 0) {
            throw new IllegalArgumentException("Min stock must not be negative.");
        }
        this.minStock = minStock;
    }

    public final void setCondition(EquipmentCondition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition is required.");
        }
        this.condition = condition;
    }

    public final void setLocation(String location) {
        this.location = requireText(location, "Location");
    }

    public final void setLastUpdated(LocalDate lastUpdated) {
        if (lastUpdated == null) {
            throw new IllegalArgumentException("Last updated date is required.");
        }
        this.lastUpdated = lastUpdated;
    }

    // ----- file conversion -----

    // OOP: polymorphism - overrides BaseRecord.toFileLine()
    @Override
    public String toFileLine() {
        return String.join("|", getId(), name, category.name(), String.valueOf(quantity),
                String.valueOf(minStock), condition.name(), location, DateUtil.formatDate(lastUpdated));
    }

    /** Turns one line of equipment.txt back into an Equipment object. */
    public static Equipment fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line is empty.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("Expected " + COLUMN_COUNT + " columns but found " + parts.length + ".");
        }
        EquipmentCategory category;
        EquipmentCondition condition;
        int quantity;
        int minStock;
        try {
            category = EquipmentCategory.valueOf(parts[2].trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown equipment category: " + parts[2].trim());
        }
        try {
            condition = EquipmentCondition.valueOf(parts[5].trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown equipment condition: " + parts[5].trim());
        }
        try {
            quantity = Integer.parseInt(parts[3].trim());
            minStock = Integer.parseInt(parts[4].trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Quantity and min stock must be whole numbers.");
        }
        return new Equipment(parts[0].trim(), parts[1].trim(), category, quantity, minStock, condition,
                parts[6].trim(), DateUtil.parseDate(parts[7].trim()));
    }

    // ----- helpers -----

    /** Validator (D) already rejects empty text, '|' and line breaks. "-" is refused because files use it for "empty". */
    private static String requireText(String value, String label) {
        String text = Validator.requireText(label, value, 1, 50);
        if (text.equals("-")) {
            throw new IllegalArgumentException(label + " must not be only \"-\".");
        }
        return text;
    }
}
