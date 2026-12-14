package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import lk.ijse.evon.evonrestaurentmanagementsystem.db.DBConnection;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

// Dashboard: the four summary cards and the sales chart (paid payments of the last 7 days).
// The sidebar buttons come from BaseController.
public class DashboardController extends BaseController implements Initializable {

    private static final int CHART_DAYS = 7;

    @FXML private Label lblTotalOrders;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblTotalItems;
    @FXML private Label lblTotalRevenue;
    @FXML private LineChart<String, Number> salesChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        yAxis.setLabel("Sales (Rs.)");
        try {
            loadSummaryCards();
            loadSalesChart();
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void loadSummaryCards() throws SQLException {
        try (Connection con = openConnection()) {
            lblTotalOrders.setText(String.valueOf(queryInt(con, "SELECT COUNT(*) FROM orders")));
            lblTotalCustomers.setText(String.valueOf(queryInt(con, "SELECT COUNT(*) FROM customer")));
            lblTotalItems.setText(String.valueOf(queryInt(con, "SELECT COUNT(*) FROM menu_item")));
            // revenue = money we really received (Paid payments)
            lblTotalRevenue.setText(String.format("Rs. %,.2f",
                    queryDouble(con, "SELECT COALESCE(SUM(amount), 0) FROM payment WHERE status = 'Paid'")));
        }
    }

    // paid sales per day for the last 7 days (a day without sales shows 0)
    private void loadSalesChart() throws SQLException {
        Map<LocalDate, Double> perDay = new HashMap<>();
        String sql = "SELECT DATE(payment_date) AS d, SUM(amount) AS s FROM payment"
                + " WHERE status = 'Paid' AND DATE(payment_date) >= DATE_SUB(CURDATE(), INTERVAL ? DAY)"
                + " GROUP BY DATE(payment_date)";
        try (Connection con = openConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, CHART_DAYS - 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    perDay.put(rs.getDate("d").toLocalDate(), rs.getDouble("s"));
                }
            }
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        DateTimeFormatter label = DateTimeFormatter.ofPattern("MMM dd");
        LocalDate today = LocalDate.now();
        for (int i = CHART_DAYS - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            series.getData().add(new XYChart.Data<>(day.format(label), perDay.getOrDefault(day, 0.0)));
        }
        salesChart.getData().setAll(series);
    }

    private Connection openConnection() throws SQLException {
        Connection con = DBConnection.getConnection();
        if (con == null) {
            throw new SQLException("Cannot connect to the database. Please check that MySQL is running.");
        }
        return con;
    }

    private int queryInt(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double queryDouble(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }
}
