package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO extends BaseDAO {

    private static final String SELECT = "SELECT category_id, category_name, description FROM category";

    private Category map(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("category_id"), rs.getString("category_name"), rs.getString("description"));
    }

    public List<Category> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY category_id");
             ResultSet rs = ps.executeQuery()) {
            List<Category> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Category> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(category_id AS CHAR) LIKE ? OR category_name LIKE ? OR description LIKE ? ORDER BY category_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                List<Category> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public void insert(Category c) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("INSERT INTO category (category_name, description) VALUES (?, ?)")) {
            ps.setString(1, c.getCategoryName());
            ps.setString(2, blankToNull(c.getDescription()));
            ps.executeUpdate();
        }
    }

    public void update(Category c) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("UPDATE category SET category_name = ?, description = ? WHERE category_id = ?")) {
            ps.setString(1, c.getCategoryName());
            ps.setString(2, blankToNull(c.getDescription()));
            ps.setInt(3, c.getCategoryId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM category WHERE category_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
