package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.EmployeeDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Employee;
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

public class EmployeeController extends BaseController implements Initializable {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtEmployeeId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtContactNo;
    @FXML
    private TextField txtAddress;
    @FXML
    private TextField txtJobTitle;
    @FXML
    private ComboBox<String> cmbStatus;

    @FXML
    private TableView<Employee> tblEmployees;
    @FXML
    private TableColumn<Employee, Integer> colEmployeeId;
    @FXML
    private TableColumn<Employee, String> colName;
    @FXML
    private TableColumn<Employee, String> colContactNo;
    @FXML
    private TableColumn<Employee, String> colAddress;
    @FXML
    private TableColumn<Employee, String> colJobTitle;
    @FXML
    private TableColumn<Employee, String> colStatus;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colEmployeeId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContactNo.setCellValueFactory(new PropertyValueFactory<>("contactNo"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colJobTitle.setCellValueFactory(new PropertyValueFactory<>("jobTitle"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbStatus.getItems().setAll("Active", "Inactive");
        cmbStatus.setValue("Active");

        tblEmployees.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadTable(String keyword) {
        try {
            List<Employee> list = Validator.isBlank(keyword) ? employeeDAO.findAll() : employeeDAO.search(keyword);
            tblEmployees.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void fillForm(Employee e) {
        txtEmployeeId.setText(String.valueOf(e.getEmployeeId()));
        txtName.setText(e.getName());
        txtContactNo.setText(e.getContactNo());
        txtAddress.setText(e.getAddress());
        txtJobTitle.setText(e.getJobTitle());
        cmbStatus.setValue(e.getStatus());
    }

    private Employee readForm() {
        if (Validator.isBlank(txtName.getText())) {
            AlertService.warning("Missing data", "Employee name is required.");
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
        if (txtJobTitle.getText() != null && txtJobTitle.getText().trim().length() > 50) {
            AlertService.warning("Invalid data", "Job title must be 50 characters or less.");
            return null;
        }
        if (cmbStatus.getValue() == null) {
            AlertService.warning("Missing data", "Please select a status.");
            return null;
        }
        Employee e = new Employee();
        e.setName(txtName.getText().trim());
        e.setContactNo(txtContactNo.getText());
        e.setAddress(txtAddress.getText());
        e.setJobTitle(txtJobTitle.getText());
        e.setStatus(cmbStatus.getValue());
        if (!Validator.isBlank(txtEmployeeId.getText())) {
            e.setEmployeeId(Integer.parseInt(txtEmployeeId.getText().trim()));
        }
        return e;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtEmployeeId.getText())) {
            AlertService.warning("No row selected", "Please select an employee from the table first.");
            return false;
        }
        return true;
    }

    @FXML
    private void onAdd() {
        Employee e = readForm();
        if (e == null) {
            return;
        }
        try {
            employeeDAO.insert(e);
        } catch (SQLException ex) {
            handleSQLException(ex);
            return;
        }
        AlertService.info("Saved", "Employee added successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        Employee e = readForm();
        if (e == null) {
            return;
        }
        try {
            employeeDAO.update(e);
        } catch (SQLException ex) {
            handleSQLException(ex);
            return;
        }
        AlertService.info("Updated", "Employee updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        if (!AlertService.confirm("Delete employee",
                "Delete employee '" + txtName.getText() + "'?\n(If this employee already has orders, set the status to Inactive instead.)")) {
            return;
        }
        try {
            employeeDAO.delete(Integer.parseInt(txtEmployeeId.getText().trim()));
        } catch (SQLException ex) {
            handleSQLException(ex);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        txtEmployeeId.clear();
        txtName.clear();
        txtContactNo.clear();
        txtAddress.clear();
        txtJobTitle.clear();
        cmbStatus.setValue("Active");
        tblEmployees.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
