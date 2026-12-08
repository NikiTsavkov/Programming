package hardwareinventory;

public class DashboardStatistics {

    private final int totalProducts;
    private final int totalUnits;
    private final double inventoryValue;
    private final int lowStock;
    private final int outOfStock;

    public DashboardStatistics(int totalProducts, int totalUnits,
            double inventoryValue, int lowStock, int outOfStock) {

        this.totalProducts = totalProducts;
        this.totalUnits = totalUnits;
        this.inventoryValue = inventoryValue;
        this.lowStock = lowStock;
        this.outOfStock = outOfStock;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public double getInventoryValue() {
        return inventoryValue;
    }

    public int getLowStock() {
        return lowStock;
    }

    public int getOutOfStock() {
        return outOfStock;
    }
}