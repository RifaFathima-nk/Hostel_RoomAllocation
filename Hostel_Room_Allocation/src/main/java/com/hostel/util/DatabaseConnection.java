package com.hostel.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "hostel_db";
    private static final String USER = "root";
    private static final String PASS = "mcaadithya1"; // Or "root", depending on setup

    private static Connection connection = null;

    private DatabaseConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Connect without DB name first to create it if it doesn't exist
                Connection tempConn = DriverManager.getConnection(DB_URL, USER, PASS);
                Statement stmt = tempConn.createStatement();
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                stmt.close();
                tempConn.close();

                // Now connect to the database
                String fullUrl = DB_URL + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                connection = DriverManager.getConnection(fullUrl, USER, PASS);

                // Execute schema.sql to ensure tables exist
                initializeDatabase();
            }
            return connection;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to connect to database. Ensure MySQL is running on localhost:3306.");
            return null;
        }
    }

    private static void initializeDatabase() {
        try {
            InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("schema.sql");
            if (in == null) return;
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                // Ignore comments
                if(line.trim().startsWith("--")) continue;
                sql.append(line);
                if (line.trim().endsWith(";")) {
                    Statement stmt = connection.createStatement();
                    stmt.execute(sql.toString());
                    stmt.close();
                    sql.setLength(0); // Reset for next statement
                }
            }
            reader.close();
            
            // Safe migration for existing databases
            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE users ADD COLUMN department VARCHAR(100)");
                stmt.close();
            } catch (Exception ex) {}

            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE users ADD COLUMN admin_message VARCHAR(255)");
                stmt.close();
            } catch (Exception ex) {}

            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE users ADD COLUMN linked_student_username VARCHAR(50)");
                stmt.close();
            } catch (Exception ex) {}

            // We must alter role to include PARENT
            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE users MODIFY COLUMN role ENUM('ADMIN', 'STUDENT', 'PARENT') NOT NULL");
                stmt.close();
            } catch (Exception ex) {}

            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE requests ADD COLUMN admin_message VARCHAR(255)");
                stmt.close();
            } catch (Exception ex) {}

            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE complaints ADD COLUMN admin_reply VARCHAR(255)");
                stmt.close();
            } catch (Exception ex) {}
            
            try {
                Statement stmt = connection.createStatement();
                String createLeaves = "CREATE TABLE IF NOT EXISTS leaves (" +
                        "leave_id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "student_id INT NOT NULL, " +
                        "start_date DATE NOT NULL, " +
                        "end_date DATE NOT NULL, " +
                        "reason TEXT NOT NULL, " +
                        "status ENUM('PENDING_PARENT', 'PENDING_ADMIN', 'APPROVED', 'REJECTED') DEFAULT 'PENDING_PARENT', " +
                        "admin_reply VARCHAR(255), " +
                        "request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")";
                stmt.execute(createLeaves);
                stmt.close();
            } catch (Exception ex) {
                System.err.println("Failed to create leaves table: " + ex.getMessage());
            }
            
            try {
                Statement stmt = connection.createStatement();
                stmt.execute("ALTER TABLE leaves MODIFY COLUMN status ENUM('PENDING', 'PENDING_PARENT', 'PENDING_ADMIN', 'APPROVED', 'REJECTED') DEFAULT 'PENDING_PARENT'");
                stmt.close();
            } catch (Exception ex) {
                System.err.println("Failed to alter leaves status enum: " + ex.getMessage());
            }

            try {
                Statement stmt = connection.createStatement();
                stmt.execute("UPDATE leaves SET status = 'PENDING_PARENT' WHERE status = 'PENDING'");
                stmt.close();
            } catch (Exception ex) {}
            
            try {
                Statement stmt = connection.createStatement();
                String createAlerts = "CREATE TABLE IF NOT EXISTS alerts (" +
                        "alert_id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "sender_id INT NOT NULL, " +
                        "target_group ENUM('ALL', 'STUDENTS', 'STAFF', 'PARENTS') NOT NULL, " +
                        "priority ENUM('NORMAL', 'HIGH', 'EMERGENCY') DEFAULT 'NORMAL', " +
                        "title VARCHAR(100) NOT NULL, " +
                        "message TEXT NOT NULL, " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")";
                stmt.execute(createAlerts);
                stmt.close();
            } catch (Exception ex) {
                System.err.println("Failed to create alerts table: " + ex.getMessage());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error executing schema.sql");
        }
    }
}
