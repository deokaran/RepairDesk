import java.util.ArrayList;
import java.util.Scanner;

public class RepairDesk {
    ArrayList<RepairItem> repairRequests = new ArrayList<>();
    ArrayList<RepairItem> acceptedItems = new ArrayList<>();
    Scanner scanner = new Scanner(System.in);
    int nextId = 1;

    public static void main(String[] args) {
        RepairDesk app = new RepairDesk();
        app.start();
    }

    void start() {
        while (true) {
            System.out.println("\n*** RepairDesk ***");
            System.out.println("1. Repairer Login");
            System.out.println("2. Customer Login");
            System.out.println("3. Exit");

            int choice = readInt("Choose login: ");
            switch (choice) {
                case 1:
                    repairerMenu();
                    break;
                case 2:
                    customerMenu();
                    break;
                case 3:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    void repairerMenu() {
        while (true) {
            System.out.println("\n--- Repairer Menu ---");
            System.out.println("1. View Repair Requests Received");
            System.out.println("2. View Accepted Items");
            System.out.println("3. Accept Item");
            System.out.println("4. Change Status of Accepted Item");
            System.out.println("5. Complete Task & Enter Bill");
            System.out.println("6. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    printList("Repair Requests Received", repairRequests);
                    break;
                case 2:
                    printList("Accepted Items", acceptedItems);
                    break;
                case 3:
                    acceptItem();
                    break;
                case 4:
                    changeStatus();
                    break;
                case 5:
                    completeItem();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    void customerMenu() {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Add Item for Repair");
            System.out.println("2. View Status of Items");
            System.out.println("3. View Bill");
            System.out.println("4. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    addItem();
                    break;
                case 2:
                    viewCustomerItems();
                    break;
                case 3:
                    viewBill();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    void addItem() {
        System.out.print("Enter item name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter issue description: ");
        String issue = scanner.nextLine().trim();

        if (name.isEmpty() || issue.isEmpty()) {
            System.out.println("Item name and issue cannot be empty.");
            return;
        }

        repairRequests.add(new RepairItem(nextId++, name, issue));
        System.out.println("Item added for repair.");
    }

    void viewCustomerItems() {
        if (repairRequests.isEmpty() && acceptedItems.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        if (!repairRequests.isEmpty()) {
            printList("Pending Requests", repairRequests);
        }
        if (!acceptedItems.isEmpty()) {
            printList("Accepted Items", acceptedItems);
        }
    }

    void printList(String title, ArrayList<RepairItem> list) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        System.out.println("ID | Item | Issue | Status | Bill");
        for (RepairItem item : list) {
            String bill = item.status.equals("Completed") ? String.valueOf(item.billAmount) : "-";
            System.out.println(item.id + " | " + item.itemName + " | " + item.issue + " | " + item.status + " | " + bill);
        }
    }

    void acceptItem() {
        printList("Repair Requests Received", repairRequests);
        if (repairRequests.isEmpty()) {
            return;
        }
        int id = readInt("Enter item ID to accept: ");
        RepairItem item = findById(repairRequests, id);
        if (item == null) {
            System.out.println("Item not found in repair requests.");
            return;
        }
        repairRequests.remove(item);
        item.status = "Accepted";
        acceptedItems.add(item);
        System.out.println("Item #" + item.id + " accepted.");
    }

    void changeStatus() {
        RepairItem item = selectAcceptedItem("Enter accepted item ID: ");
        if (item == null) {
            return;
        }

        System.out.println("Select new status:");
        System.out.println("1. In Progress");
        System.out.println("2. Waiting for Parts");
        System.out.println("3. Ready for Testing");
        int option = readInt("Choice: ");
        switch (option) {
            case 1:
                item.status = "In Progress";
                break;
            case 2:
                item.status = "Waiting for Parts";
                break;
            case 3:
                item.status = "Ready for Testing";
                break;
            default:
                System.out.println("Invalid status choice.");
                return;
        }
        System.out.println("Status updated to: " + item.status);
    }

    void completeItem() {
        RepairItem item = selectAcceptedItem("Enter item ID to complete: ");
        if (item == null) {
            return;
        }

        double amount = readDouble("Enter bill amount: ");
        if (amount < 0) {
            System.out.println("Bill amount cannot be negative.");
            return;
        }
        item.status = "Completed";
        item.billAmount = amount;
        System.out.println("Item #" + item.id + " completed. Bill set to " + item.billAmount);
    }

    RepairItem selectAcceptedItem(String prompt) {
        printList("Accepted Items", acceptedItems);
        if (acceptedItems.isEmpty()) {
            return null;
        }
        int id = readInt(prompt);
        RepairItem item = findById(acceptedItems, id);
        if (item == null) {
            System.out.println("Item not found in accepted items.");
            return null;
        }
        if (item.status.equals("Completed")) {
            System.out.println("Item is already completed.");
            return null;
        }
        return item;
    }

    void viewBill() {
        double total = 0.0;
        boolean hasCompleted = false;

        System.out.println("\n--- Final Bill ---");
        for (RepairItem item : acceptedItems) {
            if (item.status.equals("Completed")) {
                hasCompleted = true;
                total += item.billAmount;
                System.out.println("#" + item.id + " " + item.itemName + " (" + item.issue + "): " + item.billAmount);
            }
        }

        if (!hasCompleted) {
            System.out.println("No completed repairs yet.");
        } else {
            System.out.println("Total Bill: " + total);
        }
    }

    RepairItem findById(ArrayList<RepairItem> list, int id) {
        for (RepairItem item : list) {
            if (item.id == id) {
                return item;
            }
        }
        return null;
    }

    int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
