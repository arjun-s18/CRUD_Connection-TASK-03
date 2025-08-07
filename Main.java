import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/IPM";
    private static final String USER = "root";
    private static final String PASS = "root";

    private Connection connection;
    private Scanner scanner;

    public Main() {
        try {
            Class.forName(JDBC_DRIVER);
            System.out.println("Connecting to database...");
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to database successfully!");
            scanner = new Scanner(System.in);
        } catch (SQLException se) {
            se.printStackTrace();
            System.err.println("Database connection failed. Check your DB_URL, USER, PASS, and ensure MySQL is running.");
        } catch (ClassNotFoundException cnfe) {
            cnfe.printStackTrace();
            System.err.println("JDBC Driver not found. Make sure mysql-connector-j-x.x.x.jar is in your classpath.");
        }
    }

    public void start() {
        if (connection == null) {
            System.err.println("Application cannot start without a database connection.");
            return;
        }

        int choice;
        do {
            displayMenu();
            System.out.print("Enter your choice: ");
            while (!scanner.hasNextInt()) {
                System.out.print("Please enter a valid number: ");
                scanner.next();
            }
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addMovie();
                    break;
                case 2:
                    viewAllMovies();
                    break;
                case 3:
                    updateMovies();
                    break;
                case 4:
                    deleteMovie();
                    break;
                case 5:
                    System.out.println("Exiting Inventory Application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println("\n------------------------------------\n");
        } while (choice != 5);

        closeResources();
    }

    private void displayMenu() {
        System.out.println("--- Simple Inventory Application ---");
        System.out.println("1. Add Movie");
        System.out.println("2. View All Movies");
        System.out.println("3. Update Movie Name/Language/Tic_Price");
        System.out.println("4. Delete Movie");
        System.out.println("5. Exit");
    }

    private void addMovie() {
        System.out.println("\n--- Add New Movie ---");
        System.out.print("Enter the ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter movie name: ");
        String name = scanner.nextLine();

        System.out.print("Enter language: ");
        String language = scanner.nextLine();

        System.out.print("Enter ticket price: ");
        double tic_price = scanner.nextDouble();

        String sql = "INSERT INTO Movie (id, name, language, tic_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, language);
            pstmt.setDouble(4, tic_price);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Movie '" + name + "' added successfully.");
            } else {
                System.out.println("Failed to add movie.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void viewAllMovies() {
        System.out.println("\n--- All Movies in Inventory ---");
        String sql = "SELECT id, name, language, tic_price FROM Movie";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No movies found in inventory.");
                return;
            }

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String language = rs.getString("language");
                double tic_price = rs.getDouble("tic_price");
                System.out.printf("ID: %d, Name: %s, Language: %s, Ticket Price: %.2f%n", id, name, language, tic_price);
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void updateMovies() {
        System.out.println("\n--- Update Movie ---");
        System.out.print("Enter Movie ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new name: ");
        String newName = scanner.nextLine();

        System.out.print("Enter new language: ");
        String newLanguage = scanner.nextLine();

        System.out.print("Enter new ticket price: ");
        double newTic_Price = scanner.nextDouble();

        String sql = "UPDATE Movie SET name = ?, language = ?, tic_price = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newName);
            pstmt.setString(2, newLanguage);
            pstmt.setDouble(3, newTic_Price);
            pstmt.setInt(4, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Movie with ID " + id + " updated successfully.");
            } else {
                System.out.println("No movie found with ID " + id + " to update.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void deleteMovie() {
        System.out.println("\n--- Delete Movie ---");
        System.out.print("Enter Movie ID to delete: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        String sql = "DELETE FROM Movie WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Movie with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No Movie found with ID " + id + " to delete.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    private void closeResources() {
        try {
            if (connection != null) {
                connection.close();
                System.out.println("Database connection closed.");
            }
            if (scanner != null) {
                scanner.close();
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}
