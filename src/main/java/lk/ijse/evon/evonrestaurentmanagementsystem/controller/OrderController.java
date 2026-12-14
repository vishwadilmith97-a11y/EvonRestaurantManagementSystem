package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.CustomerDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.dao.EmployeeDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.dao.MenuItemDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.dao.OrderDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Customer;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Employee;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.MenuItem;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.OrderItem;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.RestaurantOrder;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.SessionService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.AlertService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.SearchableComboBox;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

// Order screen. The items of the order being edited stay in memory (currentItems),
// and Add / Update save the order together with its items in one transaction.
public class OrderController extends BaseController implements Initializable {

    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    // first item in the customer list, orders.customer_id stays NULL for it
    private final Customer walkIn = new Customer(0, "Walk-in customer", null, null);

    private final ObservableList<OrderItem> currentItems = FXCollections.observableArrayList();
    // complete lists behind the searchable customer / employee boxes
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final ObservableList<Employee> employees = FXCollections.observableArrayList();

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtOrderId;
    @FXML
    private TextField txtTotal;
    @FXML
    private ComboBox<Customer> cmbCustomer;
    @FXML
    private ComboBox<Employee> cmbEmployee;
    @FXML
    private ComboBox<String> cmbOrderType;
    @FXML
    private ComboBox<String> cmbStatus;

    @FXML
    private ComboBox<MenuItem> cmbMenuItem;
    @FXML
    private TextField txtQuantity;

    @FXML
    private TableView<RestaurantOrder> tblOrders;
    @FXML
    private TableColumn<RestaurantOrder, Integer> colOrderId;
    @FXML
    private TableColumn<RestaurantOrder, String> colCustomer;
    @FXML
    private TableColumn<RestaurantOrder, String> colOrderType;
    @FXML
    private TableColumn<RestaurantOrder, String> colOrderDate;
    @FXML
    private TableColumn<RestaurantOrder, String> colStatus;
    @FXML
    private TableColumn<RestaurantOrder, BigDecimal> colTotal;

    @FXML
    private TableView<OrderItem> tblOrderItems;
    @FXML
    private TableColumn<OrderItem, String> colOiItem;
    @FXML
    private TableColumn<OrderItem, Integer> colOiQuantity;
    @FXML
    private TableColumn<OrderItem, BigDecimal> colOiUnitPrice;
    @FXML
    private TableColumn<OrderItem, BigDecimal> colOiSubtotal;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerDisplay"));
        colOrderType.setCellValueFactory(new PropertyValueFactory<>("orderType"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDateText"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        colOiItem.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colOiQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colOiUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colOiSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tblOrderItems.setItems(currentItems);

        SearchableComboBox.install(cmbCustomer, customers, this::customerText, this::customerSearch,
                "Search customer (name or ID)", walkIn);
        SearchableComboBox.install(cmbEmployee, employees, this::employeeText, this::employeeSearch,
                "Search employee (name or ID)", null);
        setPrompt(cmbOrderType, "Select Order Type");
        setPrompt(cmbMenuItem, "Select Item");
        cmbOrderType.getItems().setAll("Dine-in", "Takeaway", "Delivery");
        cmbStatus.getItems().setAll("Pending", "Preparing", "Completed", "Cancelled");
        // picking an item puts 1 in the quantity (the user can still change it)
        cmbMenuItem.valueProperty().addListener((obs, oldItem, item) -> {
            if (item != null) {
                txtQuantity.setText("1");
            }
        });
        loadLookups();
        resetForm();

        tblOrders.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        txtSearch.textProperty().addListener((obs, oldValue, text) -> onSearch());

        loadTable(null);
    }

    private void loadLookups() {
        try {
            customers.clear();
            customers.add(walkIn);
            customers.addAll(customerDAO.findAll());

            employees.clear();
            for (Employee e : employeeDAO.findAll()) {
                if ("Active".equalsIgnoreCase(e.getStatus())) {
                    employees.add(e);
                }
            }

            cmbMenuItem.setItems(FXCollections.observableArrayList(menuItemDAO.findAvailable()));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private void loadTable(String keyword) {
        try {
            List<RestaurantOrder> list = Validator.isBlank(keyword) ? orderDAO.findAll() : orderDAO.search(keyword);
            tblOrders.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    // empty form for a new order: Pending, the logged in employee, no items
    private void resetForm() {
        txtOrderId.clear();
        cmbCustomer.setValue(walkIn);
        cmbEmployee.setValue(null);
        Integer me = SessionService.getEmployeeId();
        if (me != null) {
            for (Employee e : employees) {
                if (e.getEmployeeId() == me) {
                    cmbEmployee.setValue(e);
                    break;
                }
            }
        }
        cmbOrderType.setValue(null);
        cmbStatus.setValue("Pending");
        cmbMenuItem.setValue(null);
        txtQuantity.clear();
        currentItems.clear();
        refreshTotal();
    }

    private void fillForm(RestaurantOrder o) {
        txtOrderId.setText(String.valueOf(o.getOrderId()));
        cmbOrderType.setValue(o.getOrderType());
        cmbStatus.setValue(o.getStatus());

        cmbCustomer.setValue(walkIn);
        if (o.getCustomerId() != null) {
            for (Customer c : customers) {
                if (c.getCustomerId() == o.getCustomerId()) {
                    cmbCustomer.setValue(c);
                    break;
                }
            }
        }

        Employee found = null;
        for (Employee e : employees) {
            if (e.getEmployeeId() == o.getEmployeeId()) {
                found = e;
                break;
            }
        }
        if (found == null) {   // employee is not Active any more, but we still show who took the order
            found = new Employee(o.getEmployeeId(), o.getEmployeeName(), null, null, null, "Inactive");
            employees.add(found);
        }
        cmbEmployee.setValue(found);

        try {
            currentItems.setAll(orderDAO.findItems(o.getOrderId()));
        } catch (SQLException e) {
            currentItems.clear();
            handleSQLException(e);
        }
        refreshTotal();
    }

    // what the customer / employee boxes show, and what the search looks at
    private String customerText(Customer c) {
        return c.getCustomerId() == 0 ? c.getName() : c.getCustomerId() + " - " + c.getName();
    }

    private String customerSearch(Customer c) {
        if (c.getCustomerId() == 0) {
            return "walk-in walk in walkin customer";
        }
        return c.getCustomerId() + " " + nz(c.getName()) + " " + nz(c.getContactNo());
    }

    private String employeeText(Employee e) {
        return e.getEmployeeId() + " - " + e.getName();
    }

    private String employeeSearch(Employee e) {
        return e.getEmployeeId() + " " + nz(e.getName()) + " " + nz(e.getContactNo()) + " " + nz(e.getJobTitle());
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private BigDecimal calculateTotal() {
        BigDecimal total = new BigDecimal("0.00");
        for (OrderItem i : currentItems) {
            total = total.add(i.getSubtotal());
        }
        return total;
    }

    private void refreshTotal() {
        txtTotal.setText(calculateTotal().toPlainString());
    }

    // reads the form and checks it, returns null (after showing a message) if something is wrong
    private RestaurantOrder readForm() {
        if (cmbEmployee.getValue() == null) {
            AlertService.warning("Missing data", "Please select the employee who took the order.");
            return null;
        }
        if (cmbOrderType.getValue() == null) {
            AlertService.warning("Missing data", "Please select the order type.");
            return null;
        }
        if (cmbStatus.getValue() == null) {
            AlertService.warning("Missing data", "Please select the order status.");
            return null;
        }
        if (currentItems.isEmpty()) {
            AlertService.warning("Missing data", "Add at least one item to the order.");
            return null;
        }
        RestaurantOrder o = new RestaurantOrder();
        Customer c = cmbCustomer.getValue();
        o.setCustomerId(c == null || c.getCustomerId() == 0 ? null : c.getCustomerId());
        o.setEmployeeId(cmbEmployee.getValue().getEmployeeId());
        o.setOrderType(cmbOrderType.getValue());
        o.setStatus(cmbStatus.getValue());
        o.setTotal(calculateTotal());
        if (!Validator.isBlank(txtOrderId.getText())) {
            o.setOrderId(Integer.parseInt(txtOrderId.getText().trim()));
        }
        return o;
    }

    private boolean rowSelected() {
        if (Validator.isBlank(txtOrderId.getText())) {
            AlertService.warning("No row selected", "Please select an order from the table first.");
            return false;
        }
        return true;
    }

    // a paid order is closed, its items and total can't change any more
    private boolean orderIsOpen(int orderId) {
        try {
            if (orderDAO.isPaid(orderId)) {
                AlertService.warning("Order already paid", "This order has been paid and can no longer be changed or deleted.");
                return false;
            }
            return true;
        } catch (SQLException e) {
            handleSQLException(e);
            return false;
        }
    }

    // order items

    @FXML
    private void onAddItem() {
        MenuItem m = cmbMenuItem.getValue();
        if (m == null) {
            AlertService.warning("Missing data", "Please select a menu item.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException e) {
            qty = 0;
        }
        if (qty <= 0 || qty > 999) {
            AlertService.warning("Invalid data", "Quantity must be a whole number between 1 and 999.");
            txtQuantity.requestFocus();
            return;
        }
        // same item again -> just increase its quantity
        for (int i = 0; i < currentItems.size(); i++) {
            OrderItem existing = currentItems.get(i);
            if (existing.getItemId() == m.getItemId()) {
                int newQty = existing.getQuantity() + qty;
                currentItems.set(i, new OrderItem(existing.getOrderItemId(), existing.getOrderId(), m.getItemId(),
                        m.getItemName(), newQty, existing.getUnitPrice(), existing.getUnitPrice().multiply(BigDecimal.valueOf(newQty))));
                afterItemChange();
                return;
            }
        }
        currentItems.add(new OrderItem(0, 0, m.getItemId(), m.getItemName(), qty, m.getPrice(),
                m.getPrice().multiply(BigDecimal.valueOf(qty))));
        afterItemChange();
    }

    @FXML
    private void onRemoveItem() {
        OrderItem selected = tblOrderItems.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertService.warning("No item selected", "Select an item in the Order Items table first.");
            return;
        }
        currentItems.remove(selected);
        refreshTotal();
    }

    private void afterItemChange() {
        cmbMenuItem.setValue(null);
        txtQuantity.clear();
        refreshTotal();
    }

    // order

    @FXML
    private void onAdd() {
        if (!Validator.isBlank(txtOrderId.getText())) {
            AlertService.warning("Order selected", "An existing order is selected. Press Clear to start a new order.");
            return;
        }
        RestaurantOrder o = readForm();
        if (o == null) {
            return;
        }
        int id;
        try {
            id = orderDAO.insert(o, currentItems);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Saved", "Order #" + id + " saved successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onUpdate() {
        if (!rowSelected()) {
            return;
        }
        RestaurantOrder o = readForm();
        if (o == null || !orderIsOpen(o.getOrderId())) {
            return;
        }
        try {
            orderDAO.update(o, currentItems);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        AlertService.info("Updated", "Order #" + o.getOrderId() + " updated successfully.");
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onDelete() {
        if (!rowSelected()) {
            return;
        }
        int id = Integer.parseInt(txtOrderId.getText().trim());
        if (!orderIsOpen(id)) {
            return;
        }
        if (!AlertService.confirm("Delete order", "Delete order #" + id + " and all its items?")) {
            return;
        }
        try {
            orderDAO.delete(id);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        onClear();
        loadTable(txtSearch.getText());
    }

    @FXML
    private void onClear() {
        tblOrders.getSelectionModel().clearSelection();
        resetForm();
    }

    @FXML
    private void onSearch() {
        loadTable(txtSearch.getText());
    }
}
