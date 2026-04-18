package com.example.db;
import java.io.Serializable;
import java.util.Arrays;

public class DBOperation implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization

    private String sql;
    private Object[] params;

    /**
     * Constructs a new DBOperation.
     *
     * @param sql The SQL statement to execute (e.g., INSERT, UPDATE, DELETE).
     * @param params Optional parameters for the prepared statement.
     */
    public DBOperation(String sql, Object... params) {
        this.sql = sql;
        this.params = params;
    }

    public String getSql() {
        return sql;
    }

    public Object[] getParams() {
        return params;
    }

    @Override
    public String toString() {
        return "DBOperation{" +
               "sql='" + sql + '\'' +
               ", params=" + Arrays.toString(params) +
               '}';
    }
}