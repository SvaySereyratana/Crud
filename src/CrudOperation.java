import java.sql.*;
import java.util.Scanner;

public class CrudOperation {

    private static final String url = "jdbc:postgresql://localhost:5432/test_db";
    private static final String name = "postgres";
    private static final String password = "LouisLin010823";

    private static final Scanner scanner = new Scanner(System.in);

    // Create
    public void createUser() throws SQLException {
        try (Connection con = DriverManager.getConnection(url, name, password)) {
            System.out.print("Enter user id: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter age: ");
            int age = Integer.parseInt(scanner.nextLine());

            String sql = "INSERT INTO users VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setString(2, username);
            ps.setInt(3, age);
            int rowsAffected = ps.executeUpdate();

            System.out.println(rowsAffected > 0 ? "Inserted successfully" : "Failed to insert");
        }
    }

    // Read
    public void readUserById() throws SQLException {
        System.out.print("Enter User Id: ");
        int id = Integer.parseInt(scanner.nextLine());

        if (!existById(id)) {
            System.out.println("User doesn't exist!");
            return;
        }

        try (Connection con = DriverManager.getConnection(url, name, password)) {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("-".repeat(20));
                System.out.printf("ID: %d, Name: %s, Age: %d\n", rs.getInt("id"), rs.getString("name"), rs.getInt("age"));
                System.out.println("-".repeat(20));
            }
        }
    }

    // Update
    public void updateUserById() throws SQLException {
        System.out.print("Enter id: ");
        int id = Integer.parseInt(scanner.nextLine());

        if (!existById(id)) {
            System.out.println("User not found");
            return;
        }

        System.out.print("Enter new name: ");
        String newName = scanner.nextLine();
        System.out.print("Enter new age: ");
        int newAge = Integer.parseInt(scanner.nextLine());

        try (Connection con = DriverManager.getConnection(url, name, password)) {
            String sql = "UPDATE users SET name = ?, age = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, newName);
            ps.setInt(2, newAge);
            ps.setInt(3, id);

            int rowsAffected = ps.executeUpdate();
            System.out.println(rowsAffected > 0 ? "Updated successfully" : "Update failed");
        }
    }

    // Delete
    public void deleteUserById() throws SQLException {
        System.out.print("Enter user ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        if (!existById(id)) {
            System.out.println("User not found");
            return;
        }

        try (Connection con = DriverManager.getConnection(url, name, password)) {
            String sql = "DELETE FROM users WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();
            System.out.println(rowsAffected > 0 ? "Deleted successfully" : "Delete failed");
        }
    }

    // Read all users
    public void readAllUsers() throws SQLException {
        try (Connection con = DriverManager.getConnection(url, name, password)) {
            String sql = "SELECT * FROM users";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                System.out.println("-".repeat(20));
                System.out.printf("ID: %d, Name: %s, Age: %d\n", rs.getInt("id"), rs.getString("name"), rs.getInt("age"));
                System.out.println("-".repeat(20));
            }
        }
    }

    // Check user exist
    public boolean existById(int id) throws SQLException {
        try (Connection con = DriverManager.getConnection(url, name, password)) {
            String sql = "SELECT 1 FROM users WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // Main method
    public static void main(String[] args) {
        CrudOperation op = new CrudOperation();

        while (true) {
            System.out.println("""
                    1. Add user
                    2. Find by ID
                    3. Update by ID
                    4. Delete by ID
                    5. Read all
                    0. Exit program
                    """);
            System.out.print("Enter option: ");
            int opt = Integer.parseInt(scanner.nextLine());

            if (opt == 0) break;

            try {
                switch (opt) {
                    case 1 -> op.createUser();
                    case 2 -> op.readUserById();
                    case 3 -> op.updateUserById();
                    case 4 -> op.deleteUserById();
                    case 5 -> op.readAllUsers();
                    default -> System.out.println("Invalid option!");
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
