import java.util.*;

public class WasteReport extends Report {

    private ArrayList<WasteRecord> wasteRecords;

    public WasteReport(ArrayList<WasteRecord> wasteRecords) {
        this.wasteRecords = new ArrayList<>(wasteRecords);
    }

    @Override
    protected String getTitle() {//override, creating its own getTitle (polymorphism)
        return "WASTE REPORT";
    }

    @Override
    protected boolean hasData() {
        return !wasteRecords.isEmpty();
    }

    @Override
    protected String getEmptyMessage() {
        return "No waste records available for reporting.";
    }

    @Override
    protected void printBody() {

    int totalWasteQuantity = 0; //stores  waste qty
    double totalEstimatedLoss = 0; //estimated loss

    for (WasteRecord record : wasteRecords) {
        totalWasteQuantity += record.getQuantity(); //gets the qty from the waste record
        totalEstimatedLoss += record.getEstimatedLoss(); //gets the values from waste record
    }

    int highestQuantity = 0;

    for (WasteRecord record : wasteRecords) {//Finds the highest total quantity wasted by any single category
        int categoryTotal = getCategoryTotal(record.getCategory()); //gets each groceries quantity

        if (categoryTotal > highestQuantity) { //assigns the current highest quantity
            highestQuantity = categoryTotal;
        }
    }

    System.out.println("Total Waste Records: " + wasteRecords.size());
    System.out.println("Total Items Wasted: " + totalWasteQuantity);
    System.out.printf("Total Estimated Loss: PHP %.2f%n", totalEstimatedLoss);

    System.out.println("\nMost Wasted Category:");

    ArrayList<String> printed = new ArrayList<>();//print every category that matches the highest total to handles tied category

    for (WasteRecord record : wasteRecords) {
        String category = record.getCategory();

        if (!printed.contains(category) && getCategoryTotal(category) == highestQuantity) { //checks if the category has been printed and 
            System.out.println(category + " - " + highestQuantity + " item(s)"); //category's total quantity matches the highest quantity.
            printed.add(category);
        }
    }
}

// Adds up the quantity wasted for one category
private int getCategoryTotal(String category) {
    int total = 0;

    for (WasteRecord record : wasteRecords) {//checks whether the category of the current record matches the category we're looking for.
        if (record.getCategory().equals(category)) {
            total += record.getQuantity();
        }
    }

    return total;
    }
}
