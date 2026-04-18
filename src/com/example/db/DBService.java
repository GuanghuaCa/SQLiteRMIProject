package com.example.db;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map; // Still needed for remoteExecuteQuery if we re-add it or for internal use

/**
 * RMI interface for database operations.
 * Now provides a single method for executing a transaction.
 */
public interface DBService extends Remote {

    /**
     * Remotely executes a list of database operations as a single transaction.
     * If all operations succeed, the transaction is committed.
     * If any operation fails, the entire transaction is rolled back.
     *
     * @param operations A list of DBOperation objects representing the SQL statements and their parameters.
     * @return true if the transaction was successfully committed, false otherwise.
     * @throws RemoteException If an RMI-related error occurs.
     * @throws SQLException If a database access error occurs on the server side (e.g., during rollback).
     */
    boolean executeTransaction(List<DBOperation> operations)
            throws RemoteException, SQLException;

    /**
     * This method is kept for demonstration purposes to show how to query data
     * outside a transaction, if needed. It's not part of the transactional
     * requirement but useful for verifying data state.
     */
    List<Map<String, Object>> remoteExecuteQuery(String sql, Object... params)
            throws RemoteException, SQLException;
}