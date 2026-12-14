package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO extends BaseDAO {

    // returns null when there is no such username
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, employee_id, username, password_hash, role, status FROM user_account WHERE username = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int employeeId = rs.getInt("employee_id");
                Integer empId = rs.wasNull() ? null : employeeId;
                return new User(rs.getInt("user_id"), empId, rs.getString("username"),
                        rs.getString("password_hash"), rs.getString("role"), rs.getString("status"));
            }
        }
    }
}
