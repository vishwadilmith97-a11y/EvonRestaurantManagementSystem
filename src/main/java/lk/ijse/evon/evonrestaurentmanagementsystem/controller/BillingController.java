package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.OrderDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.dao.PaymentDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.OrderItem;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.Payment;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.RestaurantOrder;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.AlertService;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.ReportService;
import net.sf.jasperreports.engine.JRException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

// billing screen: pick an unpaid order, choose the payment method and make the bill (payment table)
public class BillingController extends BaseController implements Initializable {

    private final OrderDAO orderDAO = new OrderDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    // true while the order list reloads, so the bill preview does not get cleared
    private boolean reloading = false;

    // payment_id of the last bill made on this screen (-1 = none yet)
    private int lastPaymentId = -1;

    @FXML
    private ComboBox<RestaurantOrder> cmbOrder;
    @FXML
    private Button btnPrintBill;
    @FXML
    private Label lblAmount;
    @FXML
    private ToggleGroup paymentGroup;
    @FXML
    private RadioButton rdoCash;
    @FXML
    private RadioButton rdoCard;
    @FXML
    private RadioButton rdoBankTransfer;

    @FXML
    private Label lblBillNo;
    @FXML
    private Label lblBillDate;
    @FXML
    private Label lblTotal;
    @FXML
    private TableView<OrderItem> tblBillItems;
    @FXML
    private TableColumn<OrderItem, String> colBillItem;
    @FXML
    private TableColumn<OrderItem, Integer> colBillQty;
    @FXML
    private TableColumn<OrderItem, BigDecimal> colBillUnitPrice;
    @FXML
    private TableColumn<OrderItem, BigDecimal> colBillAmount;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colBillItem.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colBillQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colBillUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colBillAmount.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        btnPrintBill.setDisable(true);
        setPrompt(cmbOrder, "-- Select Order --");
        cmbOrder.valueProperty().addListener((obs, oldValue, order) -> {
            if (!reloading) {
                showPreview(order);
            }
        });

        loadOrders();
    }

    private void loadOrders() {
        reloading = true;
        try {
            cmbOrder.setItems(FXCollections.observableArrayList(orderDAO.findUnpaid()));
            cmbOrder.setValue(null);
        } catch (SQLException e) {
            handleSQLException(e);
        } finally {
            reloading = false;
        }
    }

    // shows the items and total of the chosen order on the bill (not paid yet)
    private void showPreview(RestaurantOrder order) {
        if (order == null) {
            lblAmount.setText("Rs. 0.00");
            lblTotal.setText("Rs. 0.00");
            lblBillNo.setText("-");
            lblBillDate.setText("-");
            tblBillItems.getItems().clear();
            return;
        }
        lblAmount.setText("Rs. " + order.getTotal());
        lblTotal.setText("Rs. " + order.getTotal());
        lblBillNo.setText("-");
        lblBillDate.setText("-");
        try {
            tblBillItems.setItems(FXCollections.observableArrayList(orderDAO.findItems(order.getOrderId())));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    private String selectedMethod() {
        Toggle t = paymentGroup.getSelectedToggle();
        if (t == rdoCash) {
            return "Cash";
        }
        if (t == rdoCard) {
            return "Card";
        }
        if (t == rdoBankTransfer) {
            return "Bank Transfer";
        }
        return null;
    }

    @FXML
    private void onGenerateBill() {
        RestaurantOrder order = cmbOrder.getValue();
        if (order == null) {
            AlertService.warning("Missing data", "Please select an order.");
            return;
        }
        String method = selectedMethod();
        if (method == null) {
            AlertService.warning("Missing data", "Please select a payment method.");
            return;
        }
        if (!AlertService.confirm("Generate bill",
                "Receive Rs. " + order.getTotal() + " by " + method + " for order #" + order.getOrderId() + "?")) {
            return;
        }

        Payment payment = new Payment();
        payment.setOrderId(order.getOrderId());
        payment.setAmount(order.getTotal());
        payment.setMethod(method);
        payment.setStatus("Paid");
        try {
            payment = paymentDAO.insert(payment);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }

        // the bill stays on screen; the paid order just disappears from the list
        lblBillNo.setText(payment.getBillNo());
        lblBillDate.setText(payment.getPaymentDateText());
        loadOrders();
        paymentGroup.selectToggle(null);
        lblAmount.setText("Rs. 0.00");
        lastPaymentId = payment.getPaymentId();
        btnPrintBill.setDisable(false);
        AlertService.info("Payment saved", "Bill " + payment.getBillNo() + " generated successfully.");
        openBill(lastPaymentId);
    }

    // opens the last bill again so it can be printed or saved as PDF
    @FXML
    private void onPrintBill() {
        if (lastPaymentId > 0) {
            openBill(lastPaymentId);
        }
    }

    private void openBill(int paymentId) {
        try {
            ReportService.showBill(paymentId);
        } catch (SQLException e) {
            handleSQLException(e);
        } catch (JRException e) {
            e.printStackTrace();
            AlertService.error("Report error", e.getMessage());
        }
    }
}
