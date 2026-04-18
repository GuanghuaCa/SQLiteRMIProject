package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SQLiteManager {

    private static final String DB_URL = "jdbc:sqlite:/home/laotong/java/SQLiteRMIProject/db/CSCI7785_database.db"; 
    /**
     * Establishes a connection to the SQLite database.
     * This connection will be managed externally for transaction purposes.
     *
     * @return A Connection object to the database.
     * @throws SQLException If a database access error occurs.
     */
    public Connection connect() throws SQLException {
        Connection conn = null;
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("Connected to SQLite database successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
            throw new SQLException("SQLite JDBC driver not found.", e);
        } catch (SQLException e) {
            System.err.println("Failed to connect to SQLite database: " + e.getMessage());
            throw e;
        }
        return conn;
    }

    /**
     * Initializes the database by creating necessary tables if they don't exist.
     * This method is called when the DBServiceImpl starts.
     */
    public void initializeDatabase() {
        
        try (Connection conn = connect(); // Use a fresh connection for initialization
             
             ) {
            System.out.println("Database connected successfully.");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    /**
     * Executes a SQL SELECT query using an existing connection and returns the results as a list of maps.
     * Each map represents a row, with column names as keys and column values as values.
     *
     * @param conn The database connection to use for the query.
     * @param sql The SQL SELECT query to execute.
     * @param params Optional parameters to set on the PreparedStatement.
     * @return A list of maps, where each map is a row of the result set.
     * @throws SQLException If a database access error occurs.
     */
    public List<Map<String, Object>> executeQuery(Connection conn, String sql, Object... params) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameters if provided
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object columnValue = rs.getObject(i);
                        row.put(columnName, columnValue);
                    }
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error executing query: " + e.getMessage());
            throw e;
        }
        return results;
    }

    /**
     * Executes a SQL INSERT, UPDATE, or DELETE statement using an existing connection.
     *
     * @param conn The database connection to use for the update.
     * @param sql The SQL statement to execute.
     * @param params Optional parameters to set on the PreparedStatement.
     * @return The number of rows affected by the statement.
     * @throws SQLException If a database access error occurs.
     */
    public int executeUpdate(Connection conn, String sql, Object... params) throws SQLException {
        int affectedRows = 0;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameters if provided
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            affectedRows = pstmt.executeUpdate();
            System.out.println("Rows affected by statement: " + affectedRows + " for SQL: " + sql);
        } catch (SQLException e) {
            System.err.println("Error executing update: " + e.getMessage() + " for SQL: " + sql);
            throw e;
        }
        return affectedRows;
    }
}