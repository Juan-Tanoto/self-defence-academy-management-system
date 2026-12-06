package group39.model;

/**
 * Stock level of an equipment item.
 * It is never stored in a file; Equipment.getStockStatus() calculates it from quantity and minStock.
 */
public enum StockStatus {
    OK("OK"),
    LOW("LOW"),
    OUT("OUT OF STOCK");

    private final String label;

    StockStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** LOW and OUT both mean the item should be restocked. */
    public boolean needsRestock() {
        return this != OK;
    }
}
