package com.example.db;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation of the DBService RMI interface.
 * This class performs the actual database operations by delegating to SQLiteManager.
 * It extends UnicastRemoteObject to make itself available for remote calls.
 * Now handles transactional logic.
 */
public class DBServiceImpl extends UnicastRemoteObject implements DBService {

    private SQLiteManager dbManager;

    /**
     * Constructor for DBServiceImpl.
     *
     * @throws RemoteException If an RMI-related error occurs during object export.
     */
    public DBServiceImpl() throws RemoteException {
        super(); // Call the constructor of UnicastRemoteObject
        this.dbManager = new SQLiteManager();
        // Initialize the database (create tables if they don't exist)
        dbManager.initializeDatabase();
        System.out.println("DBServiceImpl initialized and database manager ready.");
    }

    /**
     * Implements the remote method for executing a list of SQL operations as a transaction.
     *
     * @param operations A list of DBOperation objects.
     * @return true if the transaction was successful, false otherwise.
     * @throws RemoteException If an RMI-related error occurs.
     * @throws SQLException If a database access error occurs (e.g., during rollback).
     */
    @Override
    public boolean executeTransaction(List<DBOperation> operations)
            throws RemoteException, SQLException {
        Connection conn = null;
        boolean transactionSuccess = false;
        System.out.println("Server received " + operations.size() + " operations.");

        try {
            conn = dbManager.connect();
            conn.setAutoCommit(false); // Start transaction

            for (DBOperation op : operations) {
                System.out.println("Server executing operation: " + op.getSql());
                dbManager.executeUpdate(conn, op.getSql(), op.getParams());
            }

            conn.commit(); // Commit transaction if all operations succeed
            transactionSuccess = true;
            System.out.println("Server: Transaction successfully committed. Good news!");

        } catch (SQLException e) {
            System.err.println("Server: Transaction failed. Bad notice! Error: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                    System.out.println("Server: Transaction rolled back.");
                } catch (SQLException rollbackEx) {
                    System.err.println("Server: Error during rollback: " + rollbackEx.getMessage());
                    throw rollbackEx; // Re-throw rollback exception if it occurs
                }
            }
            transactionSuccess = false;
            // No need to re-throw the original SQLException, as the return value indicates failure.
            // However, if the client needs specific error details, you might consider wrapping it
            // or providing a more detailed return object. For this request, false is sufficient.
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restore auto-commit mode
                    conn.close(); // Close the connection
                    System.out.println("Server: Database connection closed.");
                } catch (SQLException closeEx) {
                    System.err.println("Server: Error closing connection: " + closeEx.getMessage());
                }
            }
        }
        return transactionSuccess;
    }

    /**
     * Implements the remote method for executing SQL SELECT queries.
     * This method is kept for demonstration purposes to show how to query data
     * outside a transaction, if needed. It opens and closes its own connection.
     *
     * @param sql The SQL SELECT query string.
     * @param params Optional parameters for the prepared statement.
     * @return A list of maps, where each map represents a row of the result set.
     * @throws RemoteException If an RMI-related error occurs.
     * @throws SQLException If a database access error occurs.
     */
    @Override
    public List<Map<String, Object>> remoteExecuteQuery(String sql, Object... params)
            throws RemoteException, SQLException {
        Connection conn = null;
        List<Map<String, Object>> results = new ArrayList<>();
        try {
            conn = dbManager.connect();
            results = dbManager.executeQuery(conn, sql, params);
            System.out.println("Server received remoteExecuteQuery: " + sql);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Server: Error closing connection after query: " + e.getMessage());
                }
            }
        }
        return results;
    }
}
