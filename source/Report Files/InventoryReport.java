import java.util.*;

public class InventoryReport extends Report {

    private ArrayList<GroceryItem> groceries;

    public InventoryReport(ArrayList<GroceryItem> groceries) {
        this.groceries = new ArrayList<>(groceries);
    }

    @Override
    protected String getTitle() {
        return "INVENTORY REPORT";
    }

    @Override
    protected boolean hasData() {
        return !groceries.isEmpty();
    }

    @Override
    protected String getEmptyMessage() {
        return "No grocery items available for reporting.";
    }

    @Override
    protected void printBody() {

        int totalQuantity = 0;
        double totalValue = 0;

        for (GroceryItem item : groceries) {
            totalQuantity += item.getQuantity();
            totalValue += item.getPrice();
        }

        System.out.println("\nTotal Grocery Items: " + groceries.size());
        System.out.println("Total Remaining Quantity: " + totalQuantity);
        System.out.printf("Total Inventory Value: PHP %.2f%n", totalValue);
        System.out.println("\n=====================================");
    }
}
