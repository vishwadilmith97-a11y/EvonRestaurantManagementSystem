package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.MenuItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO extends BaseDAO {

    private static final String SELECT = "SELECT m.item_id, m.category_id, c.category_name, m.item_name, m.description, m.price, m.availability"
            + " FROM menu_item m JOIN category c ON c.category_id = m.category_id";

    private MenuItem map(ResultSet rs) throws SQLException {
        return new MenuItem(rs.getInt("item_id"), rs.getInt("category_id"), rs.getString("category_name"),
                rs.getString("item_name"), rs.getString("description"), rs.getBigDecimal("price"), rs.getBoolean("availability"));
    }

    public List<MenuItem> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY m.item_id");
             ResultSet rs = ps.executeQuery()) {
            List<MenuItem> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<MenuItem> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(m.item_id AS CHAR) LIKE ? OR m.item_name LIKE ? OR c.category_name LIKE ?"
                + " OR m.description LIKE ? OR CAST(m.price AS CHAR) LIKE ? ORDER BY m.item_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<MenuItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    // only the items that can be ordered right now (used by the Order screen)
    public List<MenuItem> findAvailable() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE m.availability = 1 ORDER BY m.item_name");
             ResultSet rs = ps.executeQuery()) {
            List<MenuItem> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public void insert(MenuItem m) throws SQLException {
        String sql = "INSERT INTO menu_item (category_id, item_name, description, price, availability) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getCategoryId());
            ps.setString(2, m.getItemName());
            ps.setString(3, blankToNull(m.getDescription()));
            ps.setBigDecimal(4, m.getPrice());
            ps.setBoolean(5, m.isAvailable());
            ps.executeUpdate();
        }
    }

    public void update(MenuItem m) throws SQLException {
        String sql = "UPDATE menu_item SET category_id = ?, item_name = ?, description = ?, price = ?, availability = ? WHERE item_id = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getCategoryId());
            ps.setString(2, m.getItemName());
            ps.setString(3, blankToNull(m.getDescription()));
            ps.setBigDecimal(4, m.getPrice());
            ps.setBoolean(5, m.isAvailable());
            ps.setInt(6, m.getItemId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM menu_item WHERE item_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
