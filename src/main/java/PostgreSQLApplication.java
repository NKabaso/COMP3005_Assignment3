import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class PostgreSQLApplication {
    public static void main(String[] args) {
        // JDBC & Database credentials
        String url = "jdbc:postgresql://localhost:5432/Assignment3";
        String user = "postgres";
        String password = "DanTDMFan";
        int choice = 0;

        Scanner scanner = new Scanner(System.in);
        while (choice != 5) {
            System.out.println(
                    "Do you want to \n1) View all students \n2) Add a new student \n3) Update an existing student \n4) Delete a student \n5) Quit");
            choice = scanner.nextInt();
            System.out.println();

            try {
                Class.forName("org.postgresql.Driver");
                // Connect to database
                Connection conn = DriverManager.getConnection(url, user, password);
                if (conn != null) {
                    Statement stmt = conn.createStatement();
                    switch (choice) {
                        case 1:
                            getAllStudents(stmt);
                            break;
                        case 2:
                            scanner.nextLine(); // Consume newline
                            System.out.println("Enter first name:");
                            String first_name = scanner.nextLine();
                            System.out.println("Enter last name:");
                            String last_name = scanner.nextLine();
                            System.out.println("Enter email:");
                            String email = scanner.nextLine();
                            System.out.println("Enter enrollment date (YYYY-MM-DD):");
                            String enrollment_date = scanner.nextLine();
                            Date date = Date.valueOf(enrollment_date); // Convert String to SQL Date
                            addStudent(stmt, first_name, last_name, email, date);
                            break;
                        case 3:
                            scanner.nextLine(); // Consume newline
                            System.out.println("Enter student ID to update:");
                            int student_id = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            System.out.println("Enter new first name:");
                            String new_first_name = scanner.nextLine();
                            System.out.println("Enter new last name:");
                            String new_last_name = scanner.nextLine();
                            System.out.println("Enter new email:");
                            String new_email = scanner.nextLine();
                            System.out.println("Enter new enrollment date (YYYY-MM-DD):");
                            String new_enrollment_date = scanner.nextLine();
                            Date newDate = Date.valueOf(new_enrollment_date); // Convert String to SQL Date
                            updateStudent(stmt, student_id, new_first_name, new_last_name, new_email, newDate);
                            break;
                        case 4:
                            System.out.println("Enter student ID to delete:");
                            int del_student_id = scanner.nextInt();
                            deleteStudent(stmt, del_student_id);
                            break;

                        default:
                            break;
                    }

                    stmt.close();
                } else {
                    System.out.println("Failed to make connection!");
                }
                conn.close();
            } catch (ClassNotFoundException | SQLException e) {
                e.printStackTrace();
            }
        }

    }

    public static void getAllStudents(Statement stmt) throws SQLException {
        String query = "SELECT * FROM students";
        ResultSet rs = stmt.executeQuery(query);
        while (rs.next()) {
            int student_id = rs.getInt("student_id");
            String first_name = rs.getString("first_name");
            String last_name = rs.getString("last_name");
            String email = rs.getString("email");
            String enrollment_date = rs.getString("enrollment_date");
            System.out.println("ID: " + student_id + ", First Name: " + first_name + ", Last Name: " + last_name
                    + ", Email: " + email + ", Enrollment Date: " + enrollment_date);
        }
        rs.close();
    }

    // Inserts a new student record into the students table.
    public static void addStudent(Statement stmt, String first_name, String last_name, String email, Date enrollment_date) throws SQLException {
        String query = "INSERT INTO students (first_name, last_name, email, enrollment_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = stmt.getConnection().prepareStatement(query)) {
            pstmt.setString(1, first_name);
            pstmt.setString(2, last_name);
            pstmt.setString(3, email);
            pstmt.setDate(4, enrollment_date);
            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("A new student was inserted successfully!");
            }
        }

    }

    // Updates an existing student record identified by student_id.
    public static void updateStudent(Statement stmt, int student_id, String first_name, String last_name, String email,
                                     Date enrollment_date) {
        String query = "UPDATE students SET first_name = ?, last_name = ?, email = ?, enrollment_date = ? WHERE student_id = ?";
        try (PreparedStatement pstmt = stmt.getConnection().prepareStatement(query)) {
            pstmt.setString(1, first_name);
            pstmt.setString(2, last_name);
            pstmt.setString(3, email);
            pstmt.setDate(4, enrollment_date);
            pstmt.setInt(5, student_id);
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("An existing student was updated successfully!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Deletes a student record identified by student_id.
    public static void deleteStudent(Statement stmt, int student_id) throws SQLException {
        String query = "DELETE FROM students WHERE student_id = " + student_id;
        int rowsDeleted = stmt.executeUpdate(query);
        if (rowsDeleted > 0) {
            System.out.println("A student was deleted successfully!");
        }
    }
}
