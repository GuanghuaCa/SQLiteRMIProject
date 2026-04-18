package com.example.client;

import com.example.db.DBOperation;
import com.example.db.DBService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class RMIClient {

    private static String host = "localhost"; // Default host
    private static int port = 1099; // Default port
    private static DBService service = null;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("--- RMI Database Client ---");
        configureServer(); // Allow user to configure server details first

        int choice;
        do {
            displayMenu();
            choice = getUserChoice();

            try {
                switch (choice) {
                    case 1:
                        connectToServer();
                        break;
                    case 2:
                        executeTransactionalOperations();
                        break;
                    case 3:
                        executeSingleQuery();
                        break;
                    case 4:
                        configureServer();
                        break;
                    case 5:
                        System.out.println("Exiting client. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("Client error: " + e.getMessage());
                // e.printStackTrace(); // Uncomment for full stack trace during debugging
            }
            System.out.println(); // New line for better readability
        } while (choice != 5);

        scanner.close();
    }

    /**
     * Prompts the user to configure the RMI server host and port.
     */
    private static void configureServer() {
        System.out.println("\n--- Configure Server ---");
        System.out.print("Enter RMI Server Host (default: " + host + "): ");
        String newHost = scanner.nextLine();
        if (!newHost.trim().isEmpty()) {
            host = newHost.trim();
        }

        System.out.print("Enter RMI Server Port (default: " + port + "): ");
        String portStr = scanner.nextLine();
        if (!portStr.trim().isEmpty()) {
            try {
                port = Integer.parseInt(portStr.trim());
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default: " + port);
            }
        }
        System.out.println("Server configured to: " + host + ":" + port);
        // Reset service to null so it attempts to reconnect with new settings
        service = null;
    }

    /**
     * Connects to the RMI server and looks up the DBService. This method should
     * be called before attempting any database operations.
     */
    private static void connectToServer() {
        if (service != null) {
            System.out.println("Already connected to DBService.");
            return;
        }
        try {
            System.out.println("Attempting to connect to RMI Registry on " + host + ":" + port + "...");
            Registry registry = LocateRegistry.getRegistry(host, port);
            service = (DBService) registry.lookup("DBService");
            System.out.println("DBService looked up successfully. Connected!");
        } catch (Exception e) {
            System.err.println("Failed to connect to RMI Server: " + e.getMessage());
            service = null; // Ensure service is null if connection fails
        }
    }

    /**
     * Displays the main menu options to the user.
     */
    private static void displayMenu() {
        System.out.println("--- Choose an option ---");
        System.out.println("1. Connect to Server (if not already connected)");
        System.out.println("2. Execute Transaction (Insert/Update/Delete operations)");
        System.out.println("3. Execute Single Query (Select operation)");
        System.out.println("4. Change Server Host/Port");
        System.out.println("5. Exit");
        System.out.print("Enter your choice: ");
    }

    /**
     * Reads and validates the user's menu choice.
     *
     * @return The integer choice entered by the user.
     */
    private static int getUserChoice() {
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.next(); // Consume the invalid input
            System.out.print("Enter your choice: ");
        }
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume the newline character
        return choice;
    }

    /**
     * Guides the user through performing a transactional set of operations.
     */
    private static void executeTransactionalOperations() throws SQLException, java.rmi.RemoteException {
        if (service == null) {
            System.out.println("Not connected to server. Please connect first (Option 1).");
            return;
        }

        List<DBOperation> operations = new ArrayList<>();
        System.out.println("\n--- Build Transaction Operations ---");
        int opChoice;

        do {
            System.out.println("\nSelect operation to add to transaction:");
            System.out.println("  1. Insert into EMP");
            System.out.println("  2. Update EMP");
            System.out.println("  3. Delete from EMP");
            System.out.println("  4. Finish adding operations");
            System.out.print("Enter choice: ");

            opChoice = getUserChoice();

            switch (opChoice) {
                case 1: // Insert
                    System.out.println("--- Add Insert Operation ---");
                    System.out.print("Enter Employee Number (ENO): ");
                    String eno = scanner.nextLine().trim();
                    System.out.print("Enter Employee Name (ENAME): ");
                    String ename = scanner.nextLine().trim();
                    System.out.print("Enter Employee Title (TITLE): ");
                    String title = scanner.nextLine().trim();
                    operations.add(new DBOperation("INSERT INTO EMP(ENO, ENAME, TITLE) VALUES(?, ?, ?)", eno, ename, title));
                    System.out.println("Insert operation added.");
                    break;
                case 2: // Update
                    System.out.println("--- Add Update Operation ---");
                    System.out.print("Enter column to update (e.g., ENAME, TITLE): ");
                    String columnToUpdate = scanner.nextLine().trim();
                    System.out.print("Enter new value for " + columnToUpdate + ": ");
                    String newValue = scanner.nextLine().trim();
                    System.out.print("Enter WHERE clause column (e.g., ENO, ENAME): ");
                    String whereColumn = scanner.nextLine().trim();
                    System.out.print("Enter WHERE clause value for " + whereColumn + ": ");
                    String whereValue = scanner.nextLine().trim();
                    operations.add(new DBOperation("UPDATE EMP SET " + columnToUpdate + " = ? WHERE " + whereColumn + " = ?", newValue, whereValue));
                    System.out.println("Update operation added.");
                    break;
                case 3: // Delete
                    System.out.println("--- Add Delete Operation ---");
                    System.out.print("Enter WHERE clause column (e.g., ENO, ENAME): ");
                    String deleteWhereColumn = scanner.nextLine().trim();
                    System.out.print("Enter WHERE clause value for " + deleteWhereColumn + ": ");
                    String deleteWhereValue = scanner.nextLine().trim();
                    operations.add(new DBOperation("DELETE FROM EMP WHERE " + deleteWhereColumn + " = ?", deleteWhereValue));
                    System.out.println("Delete operation added.");
                    break;
                case 4:
                    System.out.println("Finished adding operations.");
                    break;
                default:
                    System.out.println("Invalid choice. Please choose 1, 2, 3, or 4.");
            }
        } while (opChoice != 4);

        if (operations.isEmpty()) {
            System.out.println("No operations entered for the transaction.");
            return;
        }

        System.out.println("\nExecuting transaction with " + operations.size() + " operations...");
        boolean success = service.executeTransaction(operations);
        if (success) {
            System.out.println("Client: Transaction successful! Data should be committed.");
        } else {
            System.out.println("Client: Transaction failed! Data should be rolled back.");
        }
    }

    /**
     * Guides the user through performing a single SELECT query.
     */
    private static void executeSingleQuery() throws SQLException, java.rmi.RemoteException {
        if (service == null) {
            System.out.println("Not connected to server. Please connect first (Option 1).");
            return;
        }

        System.out.println("\n--- Build Query Operation (on EMP table) ---");
        String sql = "SELECT ENO, ENAME, TITLE FROM EMP";
        List<Object> params = new ArrayList<>();

        System.out.print("Do you want to add a WHERE clause? (yes/no): ");
        String addWhere = scanner.nextLine().trim().toLowerCase();

        if (addWhere.equals("yes")) {
            System.out.print("Enter WHERE clause column (ENO, ENAME, or TITLE): ");
            String whereColumn = scanner.nextLine().trim();
            System.out.print("Enter WHERE clause value for " + whereColumn + ": ");
            String whereValue = scanner.nextLine().trim();

            sql += " WHERE " + whereColumn + " = ?";
            params.add(whereValue);
        }

        System.out.println("\nExecuting query: " + sql);
        List<Map<String, Object>> results = service.remoteExecuteQuery(sql, params.toArray());

        if (results.isEmpty()) {
            System.out.println("No results found for the query.");
        } else {
            System.out.println("Query Results:");
            // Print header
            if (!results.isEmpty()) {
                for (String key : results.get(0).keySet()) {
                    System.out.printf("%-15s", key); // Adjust width as needed
                }
                System.out.println();
                for (String key : results.get(0).keySet()) {
                    System.out.printf("%-15s", "---------------"); // Separator
                }
                System.out.println();
            }

            // Print rows
            for (Map<String, Object> row : results) {
                for (Object value : row.values()) {
                    System.out.printf("%-15s", value != null ? value.toString() : "NULL");
                }
                System.out.println();
            }
        }
    }

    /**
     * Parses a comma-separated string of parameters into an Object array.
     * Attempts to convert to Integer if possible, otherwise keeps as String.
     * This method is now less critical as parameters are gathered more
     * directly.
     *
     * @param paramsLine The input string of parameters.
     * @return An array of Objects representing the parameters.
     */
    private static Object[] parseParameters(String paramsLine) {
        if (paramsLine.isEmpty()) {
            return new Object[0];
        }
        String[] paramStrings = paramsLine.split(",");
        Object[] params = new Object[paramStrings.length];
        for (int i = 0; i < paramStrings.length; i++) {
            String param = paramStrings[i].trim();
            try {
                // Try to parse as integer
                params[i] = Integer.parseInt(param);
            } catch (NumberFormatException e) {
                // If not an integer, keep as string
                params[i] = param;
            }
        }
        return params;
    }
}
