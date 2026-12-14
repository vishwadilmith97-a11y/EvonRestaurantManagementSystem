package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.CustomerDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Customer;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.AlertService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.Validator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerController extends BaseController implements Initializable {

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtCustomerId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtContactNo;
    @FXML
    private TextField txtAddress;

    @FXML
    private TableView<Customer> tblCustomers;
    @FXML
    private TableColumn<Customer, Integer> colCustomerId;
    @FXML
    private TableColumn<Customer, String> colName;
    @FXML
    private TableColumn<Customer, String> colContactNo;
    @FXML
    private TableColumn<Customer, String> colAddress;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContactNo.setCellValueFactory(new PropertyValueFactory<>("contactNo"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadTable(String keyword) {
        try {
            List<Customer> list = Validator.isBlank(keyword) ? customerDAO.findAll() : customerDAO.search(keyword);
            tblCustomers.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void fillForm(Customer c) {
        txtCustomerId.setText(String.valueOf(c.getCustomerId()));
        txtName.setText(c.getName());
        txtContactNo.setText(c.getContactNo());
        txtAddress.setText(c.getAddress());
    }

    private Customer readForm() {
        if (Validator.isBlank(txtName.getText())) {
            AlertService.warning("Missing data", "Customer name is required.");
            txtName.requestFocus();
            return null;
        }
        if (txtName.getText().trim().length() > 100) {
            AlertService.warning("Invalid data", "Name must be 100 characters or less.");
            return null;
        }
        if (!Validator.isValidPhone(txtContactNo.getText())) {
            AlertService.warning("Invalid data", "Contact number must contain 9 to 15 digits.");
            txtContactNo.requestFocus();
            return null;
        }
        if (txtAddress.getText() != null && txtAddress.getText().trim().length() > 255) {
            AlertService.warning("Invalid data", "Address must be 255 characters or less.");
            return null;
        }
        Customer c = new Customer();
        c.setName(txtName.getText().trim());
        c.setContactNo(txtContactNo.getText());
        c.setAddress(txtAddress.getText());
        if (!Validator.isBlank(txtCustomerId.getText())) {
            c.setCustomerId(Integer.parseInt(txtCustomerId.getText().trim()));
        }
        return c;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtCustomerId.getText())) {
            AlertService.warning("No row selected", "Please select a customer from the table first.");
            return false;
        }
        return true;
    }

    @FXML
    private void onAdd() {
        Customer c = readForm();
        if (c == null) {
            return;
        }
        try {
            customerDAO.insert(c);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Saved", "Customer added successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        Customer c = readForm();
        if (c == null) {
            return;
        }
        try {
            customerDAO.update(c);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Updated", "Customer updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        if (!AlertService.confirm("Delete customer", "Delete customer '" + txtName.getText() + "'?")) {
            return;
        }
        try {
            customerDAO.delete(Integer.parseInt(txtCustomerId.getText().trim()));
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        txtCustomerId.clear();
        txtName.clear();
        txtContactNo.clear();
        txtAddress.clear();
        tblCustomers.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
