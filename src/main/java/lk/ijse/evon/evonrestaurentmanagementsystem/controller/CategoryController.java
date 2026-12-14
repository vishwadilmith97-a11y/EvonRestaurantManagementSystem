package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.CategoryDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Category;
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

public class CategoryController extends BaseController implements Initializable {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtCategoryId;
    @FXML
    private TextField txtCategoryName;
    @FXML
    private TextField txtDescription;

    @FXML
    private TableView<Category> tblCategories;
    @FXML
    private TableColumn<Category, Integer> colCategoryId;
    @FXML
    private TableColumn<Category, String> colCategoryName;
    @FXML
    private TableColumn<Category, String> colDescription;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colCategoryId.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        colCategoryName.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // click a row -> fill the form
        tblCategories.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });

        // search while typing
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadTable(String keyword) {
        try {
            List<Category> list = Validator.isBlank(keyword) ? categoryDAO.findAll() : categoryDAO.search(keyword);
            tblCategories.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void fillForm(Category c) {
        txtCategoryId.setText(String.valueOf(c.getCategoryId()));
        txtCategoryName.setText(c.getCategoryName());
        txtDescription.setText(c.getDescription());
    }

    // reads the form and checks it, returns null (after showing a message) if something is wrong
    private Category readForm() {
        String name = txtCategoryName.getText();
        if (Validator.isBlank(name)) {
            AlertService.warning("Missing data", "Category name is required.");
            txtCategoryName.requestFocus();
            return null;
        }
        if (name.trim().length() > 100) {
            AlertService.warning("Invalid data", "Category name must be 100 characters or less.");
            return null;
        }
        String description = txtDescription.getText();
        if (description != null && description.trim().length() > 255) {
            AlertService.warning("Invalid data", "Description must be 255 characters or less.");
            return null;
        }
        Category c = new Category();
        c.setCategoryName(name.trim());
        c.setDescription(description);
        if (!Validator.isBlank(txtCategoryId.getText())) {
            c.setCategoryId(Integer.parseInt(txtCategoryId.getText().trim()));
        }
        return c;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtCategoryId.getText())) {
            AlertService.warning("No row selected", "Please select a category from the table first.");
            return false;
        }
        return true;
    }

    @FXML
    private void onAdd() {
        Category c = readForm();
        if (c == null) {
            return;
        }
        try {
            categoryDAO.insert(c);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Saved", "Category added successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        Category c = readForm();
        if (c == null) {
            return;
        }
        try {
            categoryDAO.update(c);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Updated", "Category updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        if (!AlertService.confirm("Delete category", "Delete category '" + txtCategoryName.getText() + "'?")) {
            return;
        }
        try {
            categoryDAO.delete(Integer.parseInt(txtCategoryId.getText().trim()));
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        txtCategoryId.clear();
        txtCategoryName.clear();
        txtDescription.clear();
        tblCategories.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
