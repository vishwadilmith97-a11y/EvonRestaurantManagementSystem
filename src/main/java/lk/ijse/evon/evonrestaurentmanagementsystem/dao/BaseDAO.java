package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.db.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

// common helpers for the DAO classes
public abstract class BaseDAO {

    // gets a connection from DBConnection, always use it inside try-with-resources
    protected Connection connect() throws SQLException {
        Connection connection = DBConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Cannot connect to the database. Please check that MySQL is running.");
        }
        return connection;
    }

    protected static String like(String keyword) {
        return "%" + (keyword == null ? "" : keyword.trim()) + "%";
    }

    protected static String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
