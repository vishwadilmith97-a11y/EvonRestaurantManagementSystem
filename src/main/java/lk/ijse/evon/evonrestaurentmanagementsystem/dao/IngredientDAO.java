package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO extends BaseDAO {

    private static final String SELECT = "SELECT ingredient_id, name, unit, stock_qty, reorder_level FROM ingredient";

    private Ingredient map(ResultSet rs) throws SQLException {
        return new Ingredient(rs.getInt("ingredient_id"), rs.getString("name"), rs.getString("unit"),
                rs.getBigDecimal("stock_qty"), rs.getBigDecimal("reorder_level"));
    }

    public List<Ingredient> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY ingredient_id");
             ResultSet rs = ps.executeQuery()) {
            List<Ingredient> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Ingredient> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(ingredient_id AS CHAR) LIKE ? OR name LIKE ? OR unit LIKE ? ORDER BY ingredient_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Ingredient> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public void insert(Ingredient i) throws SQLException {
        String sql = "INSERT INTO ingredient (name, unit, stock_qty, reorder_level) VALUES (?, ?, ?, ?)";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setString(2, i.getUnit());
            ps.setBigDecimal(3, i.getStockQty());
            ps.setBigDecimal(4, i.getReorderLevel());
            ps.executeUpdate();
        }
    }

    public void update(Ingredient i) throws SQLException {
        String sql = "UPDATE ingredient SET name = ?, unit = ?, stock_qty = ?, reorder_level = ? WHERE ingredient_id = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setString(2, i.getUnit());
            ps.setBigDecimal(3, i.getStockQty());
            ps.setBigDecimal(4, i.getReorderLevel());
            ps.setInt(5, i.getIngredientId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ingredient WHERE ingredient_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
