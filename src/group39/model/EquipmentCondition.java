package group39.model;

/**
 * Physical condition of an equipment item. Stored in equipment.txt exactly as the constant name.
 */
public enum EquipmentCondition {
    GOOD("Good"),
    FAIR("Fair"),
    DAMAGED("Damaged");

    private final String displayName;

    EquipmentCondition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
