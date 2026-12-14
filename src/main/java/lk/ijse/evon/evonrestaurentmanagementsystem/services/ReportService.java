package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import lk.ijse.evon.evonrestaurentmanagementsystem.db.DBConnection;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

// Opens the JasperReports templates from src/main/resources/reports.
// The viewer window already has Print and Save (PDF) buttons.
public final class ReportService {

    private static final String LOGO = "/images/evon-logo.png.jpeg_1.png";

    // templates are compiled once and kept here
    private static final Map<String, JasperReport> CACHE = new HashMap<>();

    private ReportService() {
    }

    // customer bill (receipt) for one payment
    public static void showBill(int paymentId) throws JRException, SQLException {
        Map<String, Object> params = baseParams();
        params.put("PAYMENT_ID", paymentId);
        show("Bill", "Bill " + String.format("B%04d", paymentId), params);
    }

    // sales report: all paid bills between the two dates (both days included)
    public static void showSalesReport(LocalDate from, LocalDate to) throws JRException, SQLException {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Object> params = baseParams();
        params.put("DATE_FROM", java.sql.Date.valueOf(from));
        params.put("DATE_TO", java.sql.Date.valueOf(to));
        params.put("PERIOD_TEXT", "Period: " + f.format(from) + "  to  " + f.format(to));
        show("SalesReport", "Sales Report", params);
    }

    private static Map<String, Object> baseParams() {
        Map<String, Object> params = new HashMap<>();
        // a stream can only be read once, so every report gets a new one
        params.put("LOGO", ReportService.class.getResourceAsStream(LOGO));
        return params;
    }

    private static void show(String template, String title, Map<String, Object> params) throws JRException, SQLException {
        JasperReport report = load(template);
        JasperPrint print;
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                throw new SQLException("Cannot connect to the database. Please check that MySQL is running.");
            }
            print = JasperFillManager.fillReport(report, params, con);
        }
        // JasperViewer is a Swing window, so open it on the Swing thread
        SwingUtilities.invokeLater(() -> {
            JasperViewer viewer = new JasperViewer(print, false);   // false = do not exit the app on close
            viewer.setTitle(title);
            viewer.setVisible(true);
        });
    }

    private static synchronized JasperReport load(String template) throws JRException {
        JasperReport report = CACHE.get(template);
        if (report == null) {
            try (InputStream in = ReportService.class.getResourceAsStream("/reports/" + template + ".jrxml")) {
                if (in == null) {
                    throw new JRException("Report template not found: /reports/" + template + ".jrxml");
                }
                report = JasperCompileManager.compileReport(in);
            } catch (IOException e) {
                throw new JRException(e);
            }
            CACHE.put(template, report);
        }
        return report;
    }
}
