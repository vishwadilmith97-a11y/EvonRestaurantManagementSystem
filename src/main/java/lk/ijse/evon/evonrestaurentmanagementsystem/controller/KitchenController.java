package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.OrderDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.KitchenRow;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.AlertService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

// Kitchen screen: an order goes Pending -> Preparing -> Completed (orders.status).
// The three tables reload every 15 seconds while this screen is open.
public class KitchenController extends BaseController implements Initializable {

    private final OrderDAO orderDAO = new OrderDAO();

    @FXML
    private TableView<KitchenRow> tblPending;
    @FXML
    private TableColumn<KitchenRow, Integer> colPendingOrderId;
    @FXML
    private TableColumn<KitchenRow, String> colPendingItem;
    @FXML
    private TableColumn<KitchenRow, Integer> colPendingQuantity;
    @FXML
    private TableColumn<KitchenRow, String> colPendingOrderType;
    @FXML
    private TableColumn<KitchenRow, String> colPendingStatus;
    @FXML
    private TableColumn<KitchenRow, Void> colPendingAction;

    @FXML
    private TableView<KitchenRow> tblPreparing;
    @FXML
    private TableColumn<KitchenRow, Integer> colPreparingOrderId;
    @FXML
    private TableColumn<KitchenRow, String> colPreparingItem;
    @FXML
    private TableColumn<KitchenRow, Integer> colPreparingQuantity;
    @FXML
    private TableColumn<KitchenRow, String> colPreparingOrderType;
    @FXML
    private TableColumn<KitchenRow, String> colPreparingStatus;
    @FXML
    private TableColumn<KitchenRow, Void> colPreparingAction;

    @FXML
    private TableView<KitchenRow> tblCompleted;
    @FXML
    private TableColumn<KitchenRow, Integer> colCompletedOrderId;
    @FXML
    private TableColumn<KitchenRow, String> colCompletedItem;
    @FXML
    private TableColumn<KitchenRow, Integer> colCompletedQuantity;
    @FXML
    private TableColumn<KitchenRow, String> colCompletedOrderType;
    @FXML
    private TableColumn<KitchenRow, String> colCompletedStatus;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bind(colPendingOrderId, colPendingItem, colPendingQuantity, colPendingOrderType, colPendingStatus);
        bind(colPreparingOrderId, colPreparingItem, colPreparingQuantity, colPreparingOrderType, colPreparingStatus);
        bind(colCompletedOrderId, colCompletedItem, colCompletedQuantity, colCompletedOrderType, colCompletedStatus);

        addActionButton(colPendingAction, "Start", "Preparing");
        addActionButton(colPreparingAction, "Done", "Completed");

        refreshAll();

        Timeline refresh = new Timeline(new KeyFrame(Duration.seconds(15), e -> refreshAll()));
        refresh.setCycleCount(Animation.INDEFINITE);
        refresh.play();
        // stop refreshing when the user leaves this screen
        tblPending.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                refresh.stop();
            }
        });
    }

    private void bind(TableColumn<KitchenRow, Integer> id, TableColumn<KitchenRow, String> item,
                      TableColumn<KitchenRow, Integer> qty, TableColumn<KitchenRow, String> type,
                      TableColumn<KitchenRow, String> status) {
        id.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        item.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        qty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        type.setCellValueFactory(new PropertyValueFactory<>("orderType"));
        status.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void addActionButton(TableColumn<KitchenRow, Void> column, String text, String nextStatus) {
        column.setCellFactory(col -> new TableCell<>() {
            private final Button button = new Button(text);

            {
                button.setStyle("-fx-background-color: #111111; -fx-text-fill: white; -fx-font-weight: bold;"
                        + " -fx-background-radius: 5px; -fx-cursor: hand;");
                button.setOnAction(e -> {
                    KitchenRow row = getTableView().getItems().get(getIndex());
                    changeStatus(row.getOrderId(), nextStatus);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : button);
            }
        });
    }

    private void changeStatus(int orderId, String status) {
        try {
            orderDAO.updateStatus(orderId, status);
        } catch (SQLException e) {
            handleSQLException(e);
            return;
        }
        refreshAll();
    }

    private void refreshAll() {
        try {
            tblPending.setItems(FXCollections.observableArrayList(orderDAO.findKitchenRows("Pending")));
            tblPreparing.setItems(FXCollections.observableArrayList(orderDAO.findKitchenRows("Preparing")));
            tblCompleted.setItems(FXCollections.observableArrayList(orderDAO.findKitchenRows("Completed")));
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }
}
