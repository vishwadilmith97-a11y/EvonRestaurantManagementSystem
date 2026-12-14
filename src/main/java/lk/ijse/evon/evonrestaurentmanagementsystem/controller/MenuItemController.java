package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.CategoryDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.dao.MenuItemDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Category;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.MenuItem;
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
import java.math.BigDecimal;

public class MenuItemController extends BaseController implements Initializable {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtItemId;
    @FXML
    private TextField txtItemName;
    @FXML
    private TextField txtPrice;
    @FXML
    private TextField txtDescription;
    @FXML
    private ComboBox<Category> cmbCategory;
    @FXML
    private CheckBox chkAvailability;

    @FXML
    private TableView<MenuItem> tblMenuItems;
    @FXML
    private TableColumn<MenuItem, Integer> colItemId;
    @FXML
    private TableColumn<MenuItem, String> colItemName;
    @FXML
    private TableColumn<MenuItem, String> colCategory;
    @FXML
    private TableColumn<MenuItem, String> colDescription;
    @FXML
    private TableColumn<MenuItem, BigDecimal> colPrice;
    @FXML
    private TableColumn<MenuItem, String> colAvailability;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colItemId.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        colItemName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colAvailability.setCellValueFactory(new PropertyValueFactory<>("availabilityText"));

        setPrompt(cmbCategory, "Select Category");
        loadCategories();

        tblMenuItems.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadCategories() {
        try {
            cmbCategory.setItems(FXCollections.observableArrayList(categoryDAO.findAll()));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void loadTable(String keyword) {
        try {
            List<MenuItem> list = Validator.isBlank(keyword) ? menuItemDAO.findAll() : menuItemDAO.search(keyword);
            tblMenuItems.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void fillForm(MenuItem m) {
        txtItemId.setText(String.valueOf(m.getItemId()));
        txtItemName.setText(m.getItemName());
        txtPrice.setText(m.getPrice() == null ? "" : m.getPrice().toPlainString());
        txtDescription.setText(m.getDescription());
        chkAvailability.setSelected(m.isAvailable());
        for (Category c : cmbCategory.getItems()) {
            if (c.getCategoryId() == m.getCategoryId()) {
                cmbCategory.setValue(c);
                break;
            }
        }
    }

    private MenuItem readForm() {
        if (Validator.isBlank(txtItemName.getText())) {
            AlertService.warning("Missing data", "Item name is required.");
            txtItemName.requestFocus();
            return null;
        }
        if (txtItemName.getText().trim().length() > 100) {
            AlertService.warning("Invalid data", "Item name must be 100 characters or less.");
            return null;
        }
        if (cmbCategory.getValue() == null) {
            AlertService.warning("Missing data", "Please select a category.");
            return null;
        }
        BigDecimal price = Validator.parseDecimal(txtPrice.getText());
        if (price == null || price.signum() <= 0 || price.scale() > 2) {
            AlertService.warning("Invalid data", "Price must be a positive number with at most 2 decimal places.");
            txtPrice.requestFocus();
            return null;
        }
        if (txtDescription.getText() != null && txtDescription.getText().trim().length() > 255) {
            AlertService.warning("Invalid data", "Description must be 255 characters or less.");
            return null;
        }
        MenuItem m = new MenuItem();
        m.setItemName(txtItemName.getText().trim());
        m.setCategoryId(cmbCategory.getValue().getCategoryId());
        m.setPrice(price);
        m.setDescription(txtDescription.getText());
        m.setAvailable(chkAvailability.isSelected());
        if (!Validator.isBlank(txtItemId.getText())) {
            m.setItemId(Integer.parseInt(txtItemId.getText().trim()));
        }
        return m;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtItemId.getText())) {
            AlertService.warning("No row selected", "Please select a menu item from the table first.");
            return false;
        }
        return true;
    }

    @FXML
    private void onAdd() {
        MenuItem m = readForm();
        if (m == null) {
            return;
        }
        try {
            menuItemDAO.insert(m);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Saved", "Menu item added successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        MenuItem m = readForm();
        if (m == null) {
            return;
        }
        try {
            menuItemDAO.update(m);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Updated", "Menu item updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        if (!AlertService.confirm("Delete menu item",
                "Delete '" + txtItemName.getText() + "'?\n(If it was already ordered, untick Available instead.)")) {
            return;
        }
        try {
            menuItemDAO.delete(Integer.parseInt(txtItemId.getText().trim()));
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        txtItemId.clear();
        txtItemName.clear();
        txtPrice.clear();
        txtDescription.clear();
        cmbCategory.setValue(null);
        chkAvailability.setSelected(true);
        tblMenuItems.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
