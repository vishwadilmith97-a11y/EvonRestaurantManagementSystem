package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO extends BaseDAO {

    private static final String SELECT = "SELECT customer_id, name, contact_no, address FROM customer";

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("customer_id"), rs.getString("name"), rs.getString("contact_no"), rs.getString("address"));
    }

    public List<Customer> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            List<Customer> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Customer> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(customer_id AS CHAR) LIKE ? OR name LIKE ? OR contact_no LIKE ? OR address LIKE ? ORDER BY customer_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Customer> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public void insert(Customer c) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("INSERT INTO customer (name, contact_no, address) VALUES (?, ?, ?)")) {
            ps.setString(1, c.getName());
            ps.setString(2, blankToNull(c.getContactNo()));
            ps.setString(3, blankToNull(c.getAddress()));
            ps.executeUpdate();
        }
    }

    public void update(Customer c) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("UPDATE customer SET name = ?, contact_no = ?, address = ? WHERE customer_id = ?")) {
            ps.setString(1, c.getName());
            ps.setString(2, blankToNull(c.getContactNo()));
            ps.setString(3, blankToNull(c.getAddress()));
            ps.setInt(4, c.getCustomerId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customer WHERE customer_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
