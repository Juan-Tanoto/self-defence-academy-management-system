package group39.model;

/**
 * Equipment category. Stored in equipment.txt exactly as the constant name.
 */
public enum EquipmentCategory {
    MAT("Mat"),
    PUNCHING_BAG("Punching Bag"),
    GLOVES("Gloves"),
    UNIFORM("Uniform"),
    PROTECTIVE_GEAR("Protective Gear"),
    OTHER("Other");

    private final String displayName;

    EquipmentCategory(String displayName) {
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
