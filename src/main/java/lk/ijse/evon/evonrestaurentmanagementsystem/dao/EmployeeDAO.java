package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO extends BaseDAO {

    private static final String SELECT = "SELECT employee_id, name, contact_no, address, job_title, status FROM employee";

    private Employee map(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("employee_id"), rs.getString("name"), rs.getString("contact_no"),
                rs.getString("address"), rs.getString("job_title"), rs.getString("status"));
    }

    public List<Employee> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY employee_id");
             ResultSet rs = ps.executeQuery()) {
            List<Employee> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Employee> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(employee_id AS CHAR) LIKE ? OR name LIKE ? OR contact_no LIKE ? OR address LIKE ?"
                + " OR job_title LIKE ? OR status LIKE ? ORDER BY employee_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO employee (name, contact_no, address, job_title, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, blankToNull(e.getContactNo()));
            ps.setString(3, blankToNull(e.getAddress()));
            ps.setString(4, blankToNull(e.getJobTitle()));
            ps.setString(5, e.getStatus());
            ps.executeUpdate();
        }
    }

    public void update(Employee e) throws SQLException {
        String sql = "UPDATE employee SET name = ?, contact_no = ?, address = ?, job_title = ?, status = ? WHERE employee_id = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, blankToNull(e.getContactNo()));
            ps.setString(3, blankToNull(e.getAddress()));
            ps.setString(4, blankToNull(e.getJobTitle()));
            ps.setString(5, e.getStatus());
            ps.setInt(6, e.getEmployeeId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM employee WHERE employee_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
