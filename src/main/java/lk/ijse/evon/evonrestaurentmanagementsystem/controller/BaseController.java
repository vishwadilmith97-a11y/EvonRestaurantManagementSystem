package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.services.AlertService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.NavigationService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.ReportService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.SessionService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.GridPane;
import net.sf.jasperreports.engine.JRException;

import java.time.LocalDate;
import java.util.Optional;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

// All the screens share the same sidebar  its button handlers are written once here
// and every screen controller just extends this class
public abstract class BaseController {

    @FXML
    protected void openDashboard(ActionEvent event) {
        go(event, "Dashboard");
    }

    @FXML
    protected void openEmployees(ActionEvent event) {
        go(event, "Employee");
    }

    @FXML
    protected void openCategories(ActionEvent event) {
        go(event, "Category");
    }

    @FXML
    protected void openMenuItems(ActionEvent event) {
        go(event, "MenuItem");
    }

    @FXML
    protected void openCustomers(ActionEvent event) {
        go(event, "Customer");
    }

    @FXML
    protected void openOrders(ActionEvent event) {
        go(event, "Order");
    }

    @FXML
    protected void openKitchen(ActionEvent event) {
        go(event, "Kitchen");
    }

    @FXML
    protected void openBilling(ActionEvent event) {
        go(event, "Billing");
    }

    @FXML
    protected void openInventory(ActionEvent event) {
        go(event, "Inventory");
    }

    @FXML
    protected void openReports(ActionEvent event) {
        DatePicker from = new DatePicker(LocalDate.now().withDayOfMonth(1));
        DatePicker to = new DatePicker(LocalDate.now());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("From"), from);
        grid.addRow(1, new Label("To"), to);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sales Report");
        dialog.setHeaderText("Select the period for the sales report");
        dialog.getDialogPane().setContent(grid);
        AlertService.applyTheme(dialog.getDialogPane());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }
        if (from.getValue() == null || to.getValue() == null) {
            AlertService.warning("Missing data", "Please select both dates.");
            return;
        }
        if (from.getValue().isAfter(to.getValue())) {
            AlertService.warning("Invalid dates", "The 'From' date must not be after the 'To' date.");
            return;
        }
        try {
            ReportService.showSalesReport(from.getValue(), to.getValue());
        } catch (SQLException e) {
            handleSQLException(e);
        } catch (JRException e) {
            e.printStackTrace();
            AlertService.error("Report error", e.getMessage());
        }
    }

    @FXML
    protected void logOut(ActionEvent event) {
        if (AlertService.confirm("Log Out", "Do you want to log out?")) {
            SessionService.clear();
            go(event, "Login");
        }
    }

    private void go(ActionEvent event, String fxmlName) {
        NavigationService.navigate((Node) event.getSource(), fxmlName);
    }

    // a non editable ComboBox loses its prompt text after setValue(null)
    // so the prompt is drawn by the button cell instead
    protected static <T> void setPrompt(ComboBox<T> comboBox, String prompt) {
        comboBox.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(prompt);
                    setStyle("-fx-text-fill: #999999;");
                } else {
                    setText(item.toString());
                    setStyle("");
                }
            }
        });
    }

    // turns a database error into a message the user can read
    protected void handleSQLException(SQLException e) {
        e.printStackTrace();
        if (e instanceof SQLIntegrityConstraintViolationException) {
            AlertService.error("Cannot complete action",
                    "This record conflicts with existing data (a duplicate value, or it is used by other records such as orders or menu items).");
        } else {
            AlertService.error("Database error", e.getMessage());
        }
    }
}
