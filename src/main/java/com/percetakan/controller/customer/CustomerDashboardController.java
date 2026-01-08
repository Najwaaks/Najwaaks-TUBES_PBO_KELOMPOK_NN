package com.percetakan.controller.customer;

import com.percetakan.dao.DatabaseConnection;
import com.percetakan.dao.OrderDAO;
import com.percetakan.model.Order;
import com.percetakan.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public class CustomerDashboardController {
    @FXML private Label welcomeLabel;
    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, Integer> colId;
    @FXML private TableColumn<Order, String> colTanggal;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private TableColumn<Order, String> colpayment;
    
    private OrderDAO orderDAO;
    private ObservableList<Order> orderList;
    
    
    public CustomerDashboardController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.orderDAO = new OrderDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void initialize() {
        // Format tanggal Indonesia
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));
        String tanggalHariIni = LocalDate.now().format(formatter).toUpperCase();
        
        // Set welcome message dengan tanggal
        welcomeLabel.setText("--- Halo " + SessionManager.getInstance().getCurrentUserName() + "! ---\n" + tanggalHariIni);
        setupTableColumns();
        loadOrderData();
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        colTanggal.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedTanggal()));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusOrder"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        colpayment.setCellValueFactory(cellData -> {
            String paymentStatus = cellData.getValue().getPaymentStatus();
            return new SimpleStringProperty(paymentStatus != null ? paymentStatus : "BELUM BAYAR");
        });
   
    }
    
    
    private void loadOrderData() {
        int customerId = SessionManager.getInstance().getCurrentCustomer().getIdCustomer();
        orderList = FXCollections.observableArrayList(orderDAO.getOrdersByCustomer(customerId));
        orderTable.setItems(orderList);
    }
    
    @FXML
    private void goToCreateOrder() {
        loadScene("/fxml/customer/CreateOrder.fxml");
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadScene("/fxml/auth/Login.fxml");
    }

    @FXML
    private void handleConfirmPayment() {
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();

        if (selectedOrder == null) {
            showAlert("Error", "Pilih order terlebih dahulu");
            return;
        }

        if (!"Selesai".equals(selectedOrder.getStatusOrder())) {
            showAlert("Info", "Pembayaran hanya dapat dilakukan untuk order dengan status Selesai");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/customer/Payment.fxml")
            );
            Stage stage = (Stage) orderTable.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));

            PaymentController controller = loader.getController();
            controller.setOrderData(
                selectedOrder.getIdOrder(),
                selectedOrder.getTotalHarga(),
                selectedOrder.getFormattedTanggal(),
                selectedOrder.getStatusOrder(),
                selectedOrder.getNamaFile()
            );

            stage.setOnHidden(event -> loadOrderData()); // Refresh data saat kembali
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal membuka halaman pembayaran");
        }
    }

    
    @FXML
    private void handleRefresh() {
        loadOrderData();
        showAlert("Info", "Data order telah diperbarui");
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void loadScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}