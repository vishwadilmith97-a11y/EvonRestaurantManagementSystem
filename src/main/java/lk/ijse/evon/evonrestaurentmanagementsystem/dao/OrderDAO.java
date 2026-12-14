package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.KitchenRow;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.OrderItem;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.RestaurantOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// orders (orders table) and their lines (order_item table)
public class OrderDAO extends BaseDAO {

    private static final String SELECT = "SELECT o.order_id, o.customer_id, c.name AS customer_name, o.employee_id, e.name AS employee_name,"
            + " o.order_type, o.order_date, o.status, o.total FROM orders o"
            + " LEFT JOIN customer c ON c.customer_id = o.customer_id"
            + " JOIN employee e ON e.employee_id = o.employee_id";

    private RestaurantOrder map(ResultSet rs) throws SQLException {
        int cid = rs.getInt("customer_id");
        Integer customerId = rs.wasNull() ? null : cid;
        Timestamp ts = rs.getTimestamp("order_date");
        LocalDateTime date = ts == null ? null : ts.toLocalDateTime();
        return new RestaurantOrder(rs.getInt("order_id"), customerId, rs.getString("customer_name"),
                rs.getInt("employee_id"), rs.getString("employee_name"), rs.getString("order_type"),
                date, rs.getString("status"), rs.getBigDecimal("total"));
    }

    public List<RestaurantOrder> findAll() throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY o.order_id DESC");
             ResultSet rs = ps.executeQuery()) {
            List<RestaurantOrder> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<RestaurantOrder> search(String keyword) throws SQLException {
        String sql = SELECT + " WHERE CAST(o.order_id AS CHAR) LIKE ? OR c.name LIKE ? OR e.name LIKE ? OR o.order_type LIKE ?"
                + " OR o.status LIKE ? OR CAST(o.order_date AS CHAR) LIKE ? ORDER BY o.order_id DESC";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = like(keyword);
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<RestaurantOrder> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<OrderItem> findItems(int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.item_id, m.item_name, oi.quantity, oi.unit_price, oi.subtotal"
                + " FROM order_item oi JOIN menu_item m ON m.item_id = oi.item_id WHERE oi.order_id = ? ORDER BY oi.order_item_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new OrderItem(rs.getInt("order_item_id"), rs.getInt("order_id"), rs.getInt("item_id"),
                            rs.getString("item_name"), rs.getInt("quantity"), rs.getBigDecimal("unit_price"), rs.getBigDecimal("subtotal")));
                }
                return list;
            }
        }
    }

    // saves the order and its items in one transaction and returns the new order id
    public int insert(RestaurantOrder o, List<OrderItem> items) throws SQLException {
        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                int id;
                String sql = "INSERT INTO orders (customer_id, employee_id, order_type, status, total) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    if (o.getCustomerId() == null) {
                        ps.setNull(1, Types.INTEGER);
                    } else {
                        ps.setInt(1, o.getCustomerId());
                    }
                    ps.setInt(2, o.getEmployeeId());
                    ps.setString(3, o.getOrderType());
                    ps.setString(4, o.getStatus());
                    ps.setBigDecimal(5, o.getTotal());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getInt(1);
                    }
                }
                insertItems(con, id, items);
                con.commit();
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // updates the order and swaps its items, all in one transaction
    public void update(RestaurantOrder o, List<OrderItem> items) throws SQLException {
        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                String sql = "UPDATE orders SET customer_id = ?, employee_id = ?, order_type = ?, status = ?, total = ? WHERE order_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    if (o.getCustomerId() == null) {
                        ps.setNull(1, Types.INTEGER);
                    } else {
                        ps.setInt(1, o.getCustomerId());
                    }
                    ps.setInt(2, o.getEmployeeId());
                    ps.setString(3, o.getOrderType());
                    ps.setString(4, o.getStatus());
                    ps.setBigDecimal(5, o.getTotal());
                    ps.setInt(6, o.getOrderId());
                    ps.executeUpdate();
                }
                deleteItems(con, o.getOrderId());
                insertItems(con, o.getOrderId(), items);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void delete(int orderId) throws SQLException {
        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                deleteItems(con, orderId);
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM orders WHERE order_id = ?")) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void updateStatus(int orderId, String status) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    // a paid order is locked, it must not be changed any more
    public boolean isPaid(int orderId) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM payment WHERE order_id = ? AND status = 'Paid' LIMIT 1")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // orders that can still be billed (not cancelled, no Paid payment yet)
    public List<RestaurantOrder> findUnpaid() throws SQLException {
        String sql = SELECT + " WHERE o.status <> 'Cancelled' AND NOT EXISTS"
                + " (SELECT 1 FROM payment p WHERE p.order_id = o.order_id AND p.status = 'Paid') ORDER BY o.order_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<RestaurantOrder> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    // one row per ordered item, for orders in the given status
    public List<KitchenRow> findKitchenRows(String status) throws SQLException {
        String sql = "SELECT o.order_id, m.item_name, oi.quantity, o.order_type, o.status FROM orders o"
                + " JOIN order_item oi ON oi.order_id = o.order_id JOIN menu_item m ON m.item_id = oi.item_id"
                + " WHERE o.status = ? ORDER BY o.order_date, o.order_id, oi.order_item_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                List<KitchenRow> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new KitchenRow(rs.getInt("order_id"), rs.getString("item_name"), rs.getInt("quantity"),
                            rs.getString("order_type"), rs.getString("status")));
                }
                return list;
            }
        }
    }

    // helpers, only used inside a transaction

    private void deleteItems(Connection con, int orderId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM order_item WHERE order_id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private void insertItems(Connection con, int orderId, List<OrderItem> items) throws SQLException {
        try {
            batchInsert(con, "INSERT INTO order_item (order_id, item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)",
                    orderId, items, true);
        } catch (SQLException e) {
            // error 3105 = subtotal is a generated column, so let mysql work it out
            if (e.getErrorCode() == 3105) {
                batchInsert(con, "INSERT INTO order_item (order_id, item_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                        orderId, items, false);
            } else {
                throw e;
            }
        }
    }

    private void batchInsert(Connection con, String sql, int orderId, List<OrderItem> items, boolean withSubtotal) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (OrderItem i : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, i.getItemId());
                ps.setInt(3, i.getQuantity());
                ps.setBigDecimal(4, i.getUnitPrice());
                if (withSubtotal) {
                    ps.setBigDecimal(5, i.getSubtotal());
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
