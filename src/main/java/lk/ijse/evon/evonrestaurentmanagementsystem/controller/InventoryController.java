package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.IngredientDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Ingredient;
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

public class InventoryController extends BaseController implements Initializable {

    private final IngredientDAO ingredientDAO = new IngredientDAO();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtIngredientId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtStockQty;
    @FXML
    private TextField txtReorderLevel;
    @FXML
    private ComboBox<String> cmbUnit;

    @FXML
    private TableView<Ingredient> tblInventory;
    @FXML
    private TableColumn<Ingredient, Integer> colIngredientId;
    @FXML
    private TableColumn<Ingredient, String> colName;
    @FXML
    private TableColumn<Ingredient, String> colUnit;
    @FXML
    private TableColumn<Ingredient, BigDecimal> colStockQty;
    @FXML
    private TableColumn<Ingredient, BigDecimal> colReorderLevel;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colIngredientId.setCellValueFactory(new PropertyValueFactory<>("ingredientId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colStockQty.setCellValueFactory(new PropertyValueFactory<>("stockQty"));
        colReorderLevel.setCellValueFactory(new PropertyValueFactory<>("reorderLevel"));

        setPrompt(cmbUnit, "Select Unit");
        cmbUnit.getItems().setAll("kg", "g", "l", "ml", "pcs", "packet", "bottle");

        // rows at or below the reorder level are bold red
        tblInventory.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(Ingredient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || !item.isLowStock()) {
                    setStyle("");
                } else {
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #B00020;");
                }
            }
        });

        tblInventory.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadTable(String keyword) {
        try {
            List<Ingredient> list = Validator.isBlank(keyword) ? ingredientDAO.findAll() : ingredientDAO.search(keyword);
            tblInventory.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void fillForm(Ingredient i) {
        txtIngredientId.setText(String.valueOf(i.getIngredientId()));
        txtName.setText(i.getName());
        cmbUnit.setValue(i.getUnit());
        txtStockQty.setText(i.getStockQty() == null ? "" : i.getStockQty().toPlainString());
        txtReorderLevel.setText(i.getReorderLevel() == null ? "" : i.getReorderLevel().toPlainString());
    }

    private Ingredient readForm() {
        if (Validator.isBlank(txtName.getText())) {
            AlertService.warning("Missing data", "Ingredient name is required.");
            txtName.requestFocus();
            return null;
        }
        if (txtName.getText().trim().length() > 100) {
            AlertService.warning("Invalid data", "Name must be 100 characters or less.");
            return null;
        }
        if (cmbUnit.getValue() == null) {
            AlertService.warning("Missing data", "Please select a unit.");
            return null;
        }
        BigDecimal stock = Validator.parseDecimal(txtStockQty.getText());
        if (stock == null || stock.signum() < 0 || stock.scale() > 2) {
            AlertService.warning("Invalid data", "Stock quantity must be a number (0 or more) with at most 2 decimal places.");
            txtStockQty.requestFocus();
            return null;
        }
        BigDecimal reorder = Validator.parseDecimal(txtReorderLevel.getText());
        if (reorder == null || reorder.signum() < 0 || reorder.scale() > 2) {
            AlertService.warning("Invalid data", "Reorder level must be a number (0 or more) with at most 2 decimal places.");
            txtReorderLevel.requestFocus();
            return null;
        }
        Ingredient i = new Ingredient();
        i.setName(txtName.getText().trim());
        i.setUnit(cmbUnit.getValue());
        i.setStockQty(stock);
        i.setReorderLevel(reorder);
        if (!Validator.isBlank(txtIngredientId.getText())) {
            i.setIngredientId(Integer.parseInt(txtIngredientId.getText().trim()));
        }
        return i;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtIngredientId.getText())) {
            AlertService.warning("No row selected", "Please select an ingredient from the table first.");
            return false;
        }
        return true;
    }

    @FXML
    private void onAdd() {
        Ingredient i = readForm();
        if (i == null) {
            return;
        }
        try {
            ingredientDAO.insert(i);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Saved", "Ingredient added successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        Ingredient i = readForm();
        if (i == null) {
            return;
        }
        try {
            ingredientDAO.update(i);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Updated", "Ingredient updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        if (!AlertService.confirm("Delete ingredient", "Delete ingredient '" + txtName.getText() + "'?")) {
            return;
        }
        try {
            ingredientDAO.delete(Integer.parseInt(txtIngredientId.getText().trim()));
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        txtIngredientId.clear();
        txtName.clear();
        txtStockQty.clear();
        txtReorderLevel.clear();
        cmbUnit.setValue(null);
        tblInventory.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
