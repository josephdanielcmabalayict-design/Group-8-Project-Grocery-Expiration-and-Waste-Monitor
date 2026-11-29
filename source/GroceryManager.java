import java.time.LocalDate;
import java.util.*;

public class GroceryManager {
    
    private ArrayList<GroceryItem> groceries; //declares an arrayList for storing the groceries
    private ArrayList<WasteRecord> wasteRecords; //arraylist for wasterecords

    private int groceryCount;
    private int wastedRecordCount;
    private int nextGroceryId; //new for simplicity

    private FileManager fileManager; // used to autosave after every change

    public GroceryManager(FileManager fileManager) { //basically connects the grocery manager to the file manager
        this.fileManager = fileManager; //an instance of fileManager

        groceries = new ArrayList<>();
        wasteRecords = new ArrayList<>(); //initializes both arraylists

        groceryCount = 0;
        wastedRecordCount = 0; //identification specifics
        nextGroceryId = 1;
    }
    
        // Give out the next unused grocery ID: 1, 2, 3, etc
    public String generateGroceryId() {
        return String.valueOf(nextGroceryId++);//returns the current value as a string, and then incremenets afterwards!
    }

    // Keep the counter going up
    private void updateNextGroceryId(String id) {
        try {
            int number = Integer.parseInt(id); //converts string to int

            if (number >= nextGroceryId) {
                nextGroceryId = number + 1;
            }

        } catch (NumberFormatException e) {
            // Old non-numeric IDs (from earlier save files) are ignored
        }
    }

    // this is the autosave feature
    public void saveChanges() {
        fileManager.saveAll(this);
    }

    // Add a grocery item
    public void addGrocery(GroceryItem item) {
        groceries.add(item);
        groceryCount++;
        saveChanges();
    }

    // Find a grocery item using its ID, mainly used in the editing a specific grocery part
    public GroceryItem findGrocery(String id) {
        for (GroceryItem item : groceries) {
            if (item.getGroceryId().equals(id)) {
                return item;
            }
        }

        return null;
    }

    //search for items with matching keywords
    public ArrayList<GroceryItem> searchGrocery(String keyword) {
        ArrayList<GroceryItem> results = new ArrayList<>();
        
        for (GroceryItem item : groceries) {
            if (item.getName().toLowerCase().contains(keyword.toLowerCase())) { //turns the name of the grocery into lowercase, 
                results.add(item);                                              // and ALSO converts the keyword to lowercase for proper matching
            }
        }

        return results;
    }

    // Delete an active grocery item. Its waste history preserved.
    public boolean deleteGrocery(String id) {
        GroceryItem item = findGrocery(id);

        if (item == null) {
            return false;
        }

        groceries.remove(item);
        groceryCount--;
        saveChanges();

        return true;
    }

    // Log consumed quantity
    public boolean logConsumed(String id, int amount) {
        GroceryItem item = findGrocery(id);

        if (item == null || amount <= 0 || amount > item.getQuantity()) {
            return false;
        }

        item.markAsConsumed(amount);

        // Remove the item if its remaining quantity is zero
        if (item.getQuantity() == 0) {
            groceries.remove(item);
            groceryCount--;
        }

        saveChanges();

        return true;
    }

    // Log wasted quantity and create a waste record
    public boolean logWasted(String id, int amount, String reason) { //used in Main, line 283
        GroceryItem item = findGrocery(id);

        if (item == null || amount <= 0 || amount > item.getQuantity()) {
            return false;
        }

        // Save item information before changing its quantity
        String groceryId = item.getGroceryId();
        String itemName = item.getName();
        String category = item.getCategory();

        double estimatedLoss = item.markAsWasted(amount);

        //this creates a new wasteRecord object.
        WasteRecord record = new WasteRecord(groceryId, itemName, category, amount, estimatedLoss, reason, LocalDate.now());
        wasteRecords.add(record);
        wastedRecordCount++;

        if (item.getQuantity() == 0) { 
            groceries.remove(item);//so when the qty is 0, it gets removed from the list!
            groceryCount--;
        }

        saveChanges();

        return true;
    }

    // Display all active grocery items
    public void displayGroceries() {
        if (groceries.isEmpty()) {
            System.out.println("\nNo grocery items found.");
            return;
        }

        System.out.println("\n================ CURRENT GROCERIES ================");

        System.out.printf(
            "%-10s %-18s %-15s %-10s %-15s %s%n", //this allows the alignement
            "ID", "Name", "Category", "Quantity", "Expiration", "Total Price"
        );

        for (GroceryItem item : groceries) {
            System.out.println(item.getDetails());
        }
    }

    // Find items that are already expired or expire within the next three days. this shows as the program boots
public void checkExpiringItems() {
    LocalDate today = LocalDate.now();

    boolean foundExpired = false;
    boolean foundExpiringSoon = false;

    System.out.println("EXPIRATION ALERTS");

    for (GroceryItem item : groceries) {
        LocalDate expiration = item.getExpirationDate();

        if (expiration.isBefore(today)) { //if expired
            if (!foundExpired) { //if true / there is an expired grocery
                System.out.println("\nAlready Expired:");
                foundExpired = true;
            }

            System.out.println("- " + item.getName());

        } else if (!expiration.isAfter(today.plusDays(3))) { //if the expiration is in 3 days
            if (!foundExpiringSoon) {
                System.out.println("\nExpiring Soon (within 3 days):");
                foundExpiringSoon = true;
            }

            System.out.println("- " + item.getName());
        }
    }

    if (!foundExpired && !foundExpiringSoon) {
        System.out.println("No expiration alerts."); //if none of either
    }
}

    // Display waste history
    public void displayWasteHistory() {
        if (wasteRecords.isEmpty()) {
            System.out.println("\nNo waste records found.");
            return;
        }

        System.out.println("\n================ WASTE HISTORY ================");

        System.out.printf(
            "%-18s %-15s %-10s %-15s %-22s %s%n",
            "Item", "Category", "Quantity",
            "Estimated Loss", "Reason", "Date"
        );

        for (WasteRecord record : wasteRecords) {
            System.out.println(record.getDetails());
        }
    }

    // Get copies of the lists so other classes cannot directly modify the manager's internal collections
    public ArrayList<GroceryItem> getGroceries() {
        return new ArrayList<>(groceries);
    }

    public ArrayList<WasteRecord> getWasteRecords() {
        return new ArrayList<>(wasteRecords);
    }

    public int getGroceryCount() {
        return groceryCount;
    }

    public int getWastedRecordCount() {
        return wastedRecordCount;
    }

    public void loadGroceries(ArrayList<GroceryItem> items) {
        groceries.clear(); //empties current list
        groceries.addAll(items); //copies all the loaded items into the manager's list
        groceryCount = groceries.size(); //makes sure the grocery count doensnt get out of sync!

        for (GroceryItem item : groceries) {
            updateNextGroceryId(item.getGroceryId()); //pushes past the highest ID in use / so no duplicate IDs
        }
    }

    public void loadWasteRecords(ArrayList<WasteRecord> records) {
        wasteRecords.clear();
        wasteRecords.addAll(records);
        wastedRecordCount = wasteRecords.size();

        for (WasteRecord record : wasteRecords) {
            updateNextGroceryId(record.getGroceryID());
        }
    }
}
