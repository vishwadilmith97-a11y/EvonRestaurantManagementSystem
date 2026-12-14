package lk.ijse.evon.evonrestaurentmanagementsystem.dao;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class PaymentDAO extends BaseDAO {

    // saves the payment and gives it back with its new id and the stored date
    public Payment insert(Payment p) throws SQLException {
        String sql = "INSERT INTO payment (order_id, amount, method, status) VALUES (?, ?, ?, ?)";
        try (Connection con = connect()) {
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getOrderId());
                ps.setBigDecimal(2, p.getAmount());
                ps.setString(3, p.getMethod());
                ps.setString(4, p.getStatus());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    p.setPaymentId(keys.getInt(1));
                }
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT payment_date FROM payment WHERE payment_id = ?")) {
                ps.setInt(1, p.getPaymentId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Timestamp ts = rs.getTimestamp("payment_date");
                        p.setPaymentDate(ts == null ? null : ts.toLocalDateTime());
                    }
                }
            }
            return p;
        }
    }
}
