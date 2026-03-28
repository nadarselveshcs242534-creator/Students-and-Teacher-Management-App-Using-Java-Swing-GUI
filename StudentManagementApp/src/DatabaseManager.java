import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    // --- IMPORTANT: CONFIGURE YOUR MYSQL CONNECTION HERE ---
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "students";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root@123"; // <-- CHANGE THIS TO YOUR MYSQL PASSWORD

    // Contains ALL fixes for connection and table creation
    private static final String DATABASE_URL = String.format(
        "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
        DB_HOST, DB_PORT, DB_NAME
    );

    // Method to get a database connection
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL, DB_USER, DB_PASS);
    }

    // Method to create the necessary tables if they don't exist
    public static void setupDatabase() {
        // Contains all schema updates
        String[] createTableStatements = {
            "CREATE TABLE IF NOT EXISTS admin (" +
            "    id INT PRIMARY KEY AUTO_INCREMENT," +
            "    username VARCHAR(240) NOT NULL UNIQUE," +
            "    password TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS students (" +
            "    student_id VARCHAR(240) PRIMARY KEY," +
            "    name TEXT," +
            "    class TEXT," +
            "    academic_year TEXT," +
            "    phone TEXT," +
            "    gender TEXT," +
            "    age INT," +
            "    username VARCHAR(240) NOT NULL UNIQUE," +
            "    password TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS teachers (" +
            "    teacher_id VARCHAR(240) PRIMARY KEY," +
            "    name TEXT," +
            "    username VARCHAR(240) NOT NULL UNIQUE," +
            "    password TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS attendance (" +
            "    id INT PRIMARY KEY AUTO_INCREMENT," +
            "    student_id VARCHAR(240) NOT NULL," +
            "    date TEXT NOT NULL," +
            "    status TEXT NOT NULL," +
            "    subject TEXT NOT NULL" + 
            ");",

            "CREATE TABLE IF NOT EXISTS homework (" +
            "    id INT PRIMARY KEY AUTO_INCREMENT," +
            "    student_id VARCHAR(240) NOT NULL," +
            "    assignment TEXT NOT NULL," +
            "    status VARCHAR(50) NOT NULL" + // UPDATED
            ");",

            "CREATE TABLE IF NOT EXISTS grades (" +
            "    id INT PRIMARY KEY AUTO_INCREMENT," +
            "    student_id VARCHAR(240) NOT NULL," +
            "    subject TEXT NOT NULL," +
            "    grade TEXT NOT NULL" +
            ");"
        };
        
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            System.out.println("Successfully connected to MySQL database.");
            for (String sql : createTableStatements) {
                stmt.execute(sql);
            }
            System.out.println("Database tables checked/created successfully.");
        } catch (SQLException e) {
            System.err.println("Database setup error: " + e.getMessage());
            e.printStackTrace(); // Print the full error for debugging
        }
    }
}