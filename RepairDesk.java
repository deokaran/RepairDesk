import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;

public class RepairDesk {
    String dbUrl = "jdbc:mysql://localhost:3306/RepairDesk";
    String dbUser = "root";
    String dbPass = "";
    Connection conn;
    Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        RepairDesk app = new RepairDesk();
        app.start();
    }

    void start() {
        if (!connectAndSetup()) {
            return;
        }

        while (true) {
            System.out.println("\n*** RepairDesk ***");
            System.out.println("1. Repairer Login");
            System.out.println("2. Customer Login");
            System.out.println("3. Customer Registration");
            System.out.println("4. Exit");

            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1:
                    repairerLogin();
                    break;
                case 2:
                    customerLogin();
                    break;
                case 3:
                    customerRegister();
                    break;
                case 4:
                    closeConnection();
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    boolean connectAndSetup() {
        try {
            conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS repairers (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "username VARCHAR(50) UNIQUE NOT NULL, " +
                        "password VARCHAR(100) NOT NULL)");

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS customers (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "username VARCHAR(50) UNIQUE NOT NULL, " +
                        "password VARCHAR(100) NOT NULL)");

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS repair_items (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "customer_id INT NOT NULL, " +
                        "item_name VARCHAR(100) NOT NULL, " +
                        "issue VARCHAR(255) NOT NULL, " +
                        "status VARCHAR(50) NOT NULL DEFAULT 'Pending', " +
                        "bill_amount DOUBLE NOT NULL DEFAULT 0, " +
                        "FOREIGN KEY (customer_id) REFERENCES customers(id))");

                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM repairers");
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO repairers (username, password) VALUES ('admin', 'admin')");
                }
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }

    void repairerLogin() {
        System.out.print("Enter repairer username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        String sql = "SELECT id FROM repairers WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Welcome, " + username + "!");
                    repairerMenu();
                } else {
                    System.out.println("Invalid username or password.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
    }

    void customerRegister() {
        System.out.print("Choose username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Choose password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        String checkSql = "SELECT id FROM customers WHERE username = ?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, username);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Username already exists. Please choose another.");
                    return;
                }
            }

            String insertSql = "INSERT INTO customers (username, password) VALUES (?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, username);
                insertPs.setString(2, password);
                insertPs.executeUpdate();
                System.out.println("Registration successful! You can now login.");
            }
        } catch (SQLException e) {
            System.out.println("Registration error: " + e.getMessage());
        }
    }

    void customerLogin() {
        System.out.print("Enter customer username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        String sql = "SELECT id FROM customers WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int customerId = rs.getInt("id");
                    System.out.println("Welcome, " + username + "!");
                    customerMenu(customerId);
                } else {
                    System.out.println("Invalid username or password.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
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
                    printList("Repair Requests Received", fetchItems("WHERE r.status = 'Pending'", null));
                    break;
                case 2:
                    printList("Accepted Items", fetchItems("WHERE r.status <> 'Pending'", null));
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

    void customerMenu(int customerId) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Add Item for Repair");
            System.out.println("2. View Status of Items");
            System.out.println("3. View Bill");
            System.out.println("4. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    addItem(customerId);
                    break;
                case 2:
                    viewCustomerItems(customerId);
                    break;
                case 3:
                    viewBill(customerId);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    void addItem(int customerId) {
        System.out.print("Enter item name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter issue description: ");
        String issue = scanner.nextLine().trim();

        if (name.isEmpty() || issue.isEmpty()) {
            System.out.println("Item name and issue cannot be empty.");
            return;
        }

        String sql = "INSERT INTO repair_items (customer_id, item_name, issue, status, bill_amount) VALUES (?, ?, ?, 'Pending', 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, name);
            ps.setString(3, issue);
            ps.executeUpdate();
            System.out.println("Item added for repair.");
        } catch (SQLException e) {
            System.out.println("Error adding item: " + e.getMessage());
        }
    }

    void viewCustomerItems(int customerId) {
        ArrayList<RepairItem> pending = fetchItems("WHERE r.customer_id = ? AND r.status = 'Pending'", customerId);
        ArrayList<RepairItem> accepted = fetchItems("WHERE r.customer_id = ? AND r.status <> 'Pending'", customerId);

        if (pending.isEmpty() && accepted.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        if (!pending.isEmpty()) {
            printList("Pending Requests", pending);
        }
        if (!accepted.isEmpty()) {
            printList("Accepted Items", accepted);
        }
    }

    ArrayList<RepairItem> fetchItems(String whereClause, Integer customerId) {
        ArrayList<RepairItem> list = new ArrayList<>();
        String sql = "SELECT r.id, c.username, r.item_name, r.issue, r.status, r.bill_amount " +
                "FROM repair_items r JOIN customers c ON r.customer_id = c.id " +
                whereClause + " ORDER BY r.id";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (customerId != null) {
                ps.setInt(1, customerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RepairItem(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("item_name"),
                            rs.getString("issue"),
                            rs.getString("status"),
                            rs.getDouble("bill_amount")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading items: " + e.getMessage());
        }
        return list;
    }

    void printList(String title, ArrayList<RepairItem> list) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        System.out.println("ID | Customer | Item | Issue | Status | Bill");
        for (RepairItem item : list) {
            String bill = item.status.equals("Completed") ? String.valueOf(item.billAmount) : "-";
            System.out.println(item.id + " | " + item.customerName + " | " + item.itemName + " | " + item.issue + " | " + item.status + " | " + bill);
        }
    }

    void acceptItem() {
        ArrayList<RepairItem> requests = fetchItems("WHERE r.status = 'Pending'", null);
        printList("Repair Requests Received", requests);
        if (requests.isEmpty()) {
            return;
        }

        int id = readInt("Enter item ID to accept: ");
        String sql = "UPDATE repair_items SET status = 'Accepted' WHERE id = ? AND status = 'Pending'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                System.out.println("Item #" + id + " accepted.");
            } else {
                System.out.println("Item not found in repair requests.");
            }
        } catch (SQLException e) {
            System.out.println("Error accepting item: " + e.getMessage());
        }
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
        String newStatus;
        switch (option) {
            case 1:
                newStatus = "In Progress";
                break;
            case 2:
                newStatus = "Waiting for Parts";
                break;
            case 3:
                newStatus = "Ready for Testing";
                break;
            default:
                System.out.println("Invalid status choice.");
                return;
        }

        String sql = "UPDATE repair_items SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, item.id);
            ps.executeUpdate();
            System.out.println("Status updated to: " + newStatus);
        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
        }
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

        String sql = "UPDATE repair_items SET status = 'Completed', bill_amount = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, item.id);
            ps.executeUpdate();
            System.out.println("Item #" + item.id + " completed. Bill set to " + amount);
        } catch (SQLException e) {
            System.out.println("Error completing item: " + e.getMessage());
        }
    }

    RepairItem selectAcceptedItem(String prompt) {
        ArrayList<RepairItem> accepted = fetchItems("WHERE r.status <> 'Pending'", null);
        printList("Accepted Items", accepted);
        if (accepted.isEmpty()) {
            return null;
        }

        int id = readInt(prompt);
        for (RepairItem item : accepted) {
            if (item.id == id) {
                if (item.status.equals("Completed")) {
                    System.out.println("Item is already completed.");
                    return null;
                }
                return item;
            }
        }
        System.out.println("Item not found in accepted items.");
        return null;
    }

    void viewBill(int customerId) {
        ArrayList<RepairItem> completed = fetchItems("WHERE r.customer_id = ? AND r.status = 'Completed'", customerId);
        double total = 0.0;

        System.out.println("\n--- Final Bill ---");
        if (completed.isEmpty()) {
            System.out.println("No completed repairs yet.");
            return;
        }

        for (RepairItem item : completed) {
            total += item.billAmount;
            System.out.println("#" + item.id + " " + item.itemName + " (" + item.issue + "): " + item.billAmount);
        }
        System.out.println("Total Bill: " + total);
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
