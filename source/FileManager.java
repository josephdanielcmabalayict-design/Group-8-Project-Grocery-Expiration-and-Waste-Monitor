import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileManager {//in short, it turns the arraylist into files, and turns the files back into arraylists

    private final String groceryFile = "groceries.txt"; //final is used to make sure the file name cant be changed
    private final String wasteFile = "waste_records.txt";

    public boolean saveGroceries(ArrayList<GroceryItem> groceries) { //receives the groceries

        try {
            PrintWriter writer = new PrintWriter(groceryFile); //creates/overwrites groceries.txt
            for (GroceryItem item : groceries) {

                writer.println(
                    item.getGroceryId() + "|" + //seperated by | 
                    item.getName() + "|" +
                    item.getCategory() + "|" +
                    item.getQuantity() + "|" +
                    item.getExpirationDate() + "|" +
                    item.getPrice() + "|" +
                    item.getUnitPrice()
                );
            }

            writer.close();
            return true;

        } catch (IOException e) {
            System.out.println("Error saving groceries.");
            return false;
        }
    }

    // Load grocery items
    public ArrayList<GroceryItem> loadGroceries() {

        ArrayList<GroceryItem> groceries = new ArrayList<>(); //empty arrayList where groceries will be stored

        try {
            File file = new File(groceryFile);//groceryFile refers to the .txt file

            if (!file.exists()) {
                return groceries; //if theres currently no files, return the empty arrayList
            }

            Scanner reader = new Scanner(file); //for the file reading

            while (reader.hasNextLine()) {//checks whether another line is available to read.

                String line = reader.nextLine(); //reads the next line from the file
                String[] data = line.split("\\|"); //seperates the lines with each | wheras the results become an array

                if (data.length == 7) {//checks per row if it has 7 pieces

                    String id = data[0];//each column becomes index
                    String name = data[1];
                    String category = data[2];
                    int quantity = Integer.parseInt(data[3]); //turns the string into its original data types
                    LocalDate expirationDate = LocalDate.parse(data[4]);
                    double price = Double.parseDouble(data[5]);
                    double unitPrice = Double.parseDouble(data[6]);

                    GroceryItem item = new GroceryItem(id, name, category, quantity, expirationDate, price, unitPrice); //creates an object with the retrived
                                                                                                                        //information and returns it
                    groceries.add(item);
                }
            }

            reader.close();

        } catch (Exception e) {
            System.out.println("Error loading groceries.");
        }

        return groceries; //when theres no more lines to read
    }

    // Save waste records
    public boolean saveWasteRecords(ArrayList<WasteRecord> records) {

        try {
            PrintWriter writer = new PrintWriter(wasteFile); //opens waste_records.txt for writing

            for (WasteRecord record : records) { //reads through all the groceries,

                writer.println(// then writes them into waste_records.txt 
                    record.getGroceryID() + "|" +
                    record.getItemName() + "|" +
                    record.getCategory() + "|" +
                    record.getQuantity() + "|" +
                    record.getEstimatedLoss() + "|" +
                    record.getDisposalReason() + "|" +
                    record.getDisposalDate()
                );
            }

            writer.close();
            return true;

        } catch (IOException e) {
            System.out.println("Error saving waste records.");
            return false;
        }
    }

    // Load waste records
    public ArrayList<WasteRecord> loadWasteRecords() {

        ArrayList<WasteRecord> records = new ArrayList<>();

        try {
            File file = new File(wasteFile);

            if (!file.exists()) {
                return records;
            }

            Scanner reader = new Scanner(file);

            while (reader.hasNextLine()) {

                String line = reader.nextLine();
                String[] data = line.split("\\|");

                if (data.length == 7) {

                WasteRecord record = new WasteRecord(data[0], data[1], data[2], Integer.parseInt(data[3]), Double.parseDouble(data[4]), 
                data[5], LocalDate.parse(data[6])); //data[5] is the reason for disposal

                    records.add(record);
                }
            }

            reader.close();

        } catch (Exception e) {
            System.out.println("Error loading waste records.");
        }

        return records;
    }

    //saves all data
    public void saveAll(GroceryManager manager) {

        boolean grocerySaved = saveGroceries(manager.getGroceries());
        boolean wasteSaved = saveWasteRecords(manager.getWasteRecords());

        if (!grocerySaved || !wasteSaved) {
            System.out.println("Error saving data."); //incase of an error
        }
    }
}
