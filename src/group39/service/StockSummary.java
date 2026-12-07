package group39.service;

/**
 * Totals shown under the Equipment Inventory Stock Report. Immutable (no setters).
 * lowCount counts items whose stock status is LOW; outCount counts items with quantity 0.
 */
public final class StockSummary {

    private final int totalTypes;
    private final int totalQuantity;
    private final int lowCount;
    private final int outCount;

    public StockSummary(int totalTypes, int totalQuantity, int lowCount, int outCount) {
        this.totalTypes = totalTypes;
        this.totalQuantity = totalQuantity;
        this.lowCount = lowCount;
        this.outCount = outCount;
    }

    public int getTotalTypes() {
        return totalTypes;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getLowCount() {
        return lowCount;
    }

    public int getOutCount() {
        return outCount;
    }

    @Override
    public String toString() {
        return "Total types: " + totalTypes + "  |  Total quantity: " + totalQuantity
                + "  |  Low stock: " + lowCount + "  |  Out of stock: " + outCount;
    }
}
