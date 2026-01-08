package com.percetakan.controller.admin;

import com.percetakan.dao.DatabaseConnection;
import com.percetakan.dao.OrderDAO;
import com.percetakan.model.Order;
import com.percetakan.model.DetailOrder;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

//class
public class OrderManagementController {
    // ========= ORDER TABLE =========
    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, Integer> colId;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colTanggal;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private TableColumn<Order, String> colpayment;
    
    @FXML private ComboBox<String> statusComboBox;
    
    // ========= DETAIL SECTION =========
    @FXML private VBox detailSection;
    @FXML private Label detailOrderId;
    @FXML private Label detailCustomer;
    @FXML private Label detailTanggal;
    @FXML private Label detailStatus;
    @FXML private Label detailPayment;
    @FXML private Label detailTotal;
    @FXML private Label detailFile;
    @FXML private Label detailTotalItems;
    
    @FXML private TableView<DetailOrder> detailProductTable;
    @FXML private TableColumn<DetailOrder, String> colDetailProduk;
    @FXML private TableColumn<DetailOrder, String> colDetailJenis;
    @FXML private TableColumn<DetailOrder, String> colDetailUkuran;
    @FXML private TableColumn<DetailOrder, Integer> colDetailJumlah;
    @FXML private TableColumn<DetailOrder, String> colDetailWarna;
    @FXML private TableColumn<DetailOrder, Double> colDetailSubtotal;
    
    //composition
    private OrderDAO orderDAO;
    private ObservableList<Order> orderList;
    private ObservableList<DetailOrder> detailProductList;
    
    //constructor
    public OrderManagementController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.orderDAO = new OrderDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal terhubung ke database");
        }
    }
    
    @FXML
    private void initialize() {
        setupOrderTable();
        setupDetailProductTable();
        setupStatusComboBox();
        loadOrderData();
        
        // Sembunyikan detail section awalnya
        detailSection.setVisible(false);
        
        // Listen for order selection changes
        orderTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    loadOrderDetail(newSelection);
                } else {
                    detailSection.setVisible(false);
                }
            }
        );
    }
    
    private void setupOrderTable() { //abstract
        colId.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        colCustomer.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCustomer().getName()));
        colTanggal.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getFormattedTanggal()));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusOrder"));
        colTotal.setCellValueFactory(cellData ->
            new SimpleDoubleProperty(cellData.getValue().getTotalHarga()).asObject()); 
        colpayment.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        
        // Custom cell factory untuk status
        colStatus.setCellFactory(column -> new TableCell<Order, String>() { //Polymorphism
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "Menunggu":
                            setStyle("-fx-text-fill: #FFA500; -fx-font-weight: bold;");
                            break;
                        case "Sedang Cetak":
                            setStyle("-fx-text-fill: #4682A9; -fx-font-weight: bold;");
                            break;
                        case "Selesai":
                            setStyle("-fx-text-fill: #1BA0E3; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
        
        // Custom cell factory untuk payment status
        //polymorphism
        colpayment.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty); 
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("SUDAH BAYAR".equals(item)) {
                        setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;"); 
                    } else {
                        setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;"); 
                    }
                }
            }
        });
    }
    
    private void setupDetailProductTable() { //abstract
        colDetailProduk.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getProduk().getNameProduk()));
        colDetailJenis.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getProduk().getJenisCetak()));
        colDetailUkuran.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getProduk().getUkuranKertas()));
        colDetailJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colDetailWarna.setCellValueFactory(new PropertyValueFactory<>("warna"));
        colDetailSubtotal.setCellValueFactory(cellData -> 
            new SimpleDoubleProperty(cellData.getValue().getSubtotal()).asObject());
        
        detailProductList = FXCollections.observableArrayList();
        detailProductTable.setItems(detailProductList);
    }
    
    private void setupStatusComboBox() {
        statusComboBox.getItems().addAll("Menunggu", "Sedang Cetak", "Selesai");
    }
    
    private void loadOrderData() { //abstract
        orderList = FXCollections.observableArrayList(orderDAO.getAllOrders());
        orderTable.setItems(orderList);
    }
    
    private void loadOrderDetail(Order order) { //abstract
        // Load full order data from database
        Order fullOrder = orderDAO.getOrderById(order.getIdOrder());
        if (fullOrder == null) {
            showAlert("Error", "Gagal memuat detail order");
            return;
        }
        
        // Tampilkan detail section
        detailSection.setVisible(true);
        
        // Set informasi order
        detailOrderId.setText("#" + fullOrder.getIdOrder());
        detailCustomer.setText(fullOrder.getCustomer().getName() + " (" + fullOrder.getCustomer().getEmail() + ")");
        detailTanggal.setText(fullOrder.getFormattedTanggal());
        detailStatus.setText(fullOrder.getStatusOrder());
        detailPayment.setText(fullOrder.getPaymentStatus());
        detailTotal.setText("Rp " + String.format("%,.2f", fullOrder.getTotalHarga()));
        detailFile.setText(fullOrder.getNamaFile());
        
        // Load detail produk
        List<DetailOrder> details = orderDAO.getOrderDetails(fullOrder.getIdOrder());
        detailProductList.setAll(details);
        
        // Set total items
        detailTotalItems.setText(details.size() + " produk");
    }
    
    @FXML
    private void handleUpdateStatus() { //abstract
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        String newStatus = statusComboBox.getValue();
        
        if (selectedOrder == null || newStatus == null) {
            showAlert("Error", "Pilih order dan status terlebih dahulu");
            return;
        }
        
        boolean success = orderDAO.updateStatusOrder(selectedOrder.getIdOrder(), newStatus);
        if (success) {
            showAlert("Success", "Status order berhasil diupdate");
            loadOrderData();
            // Refresh detail jika order yang dipilih sama``
            if (detailSection.isVisible() && selectedOrder.equals(orderTable.getSelectionModel().getSelectedItem())) {
                loadOrderDetail(selectedOrder);
            }
        } else {
            showAlert("Error", "Gagal mengupdate status order");
        }
    }
    
    @FXML
    private void handleDeleteOrder() { //abstract
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Error", "Pilih order yang akan dihapus");
            return;
        }
        
        if (!"Selesai".equals(selectedOrder.getStatusOrder())) {
            showAlert("Error", "Hanya order yang sudah selesai yang bisa dihapus");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Yakin ingin menghapus order #" + selectedOrder.getIdOrder() + "?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = orderDAO.deleteOrder(selectedOrder.getIdOrder());
                if (success) {
                    showAlert("Success", "Order berhasil dihapus");
                    loadOrderData();
                    detailSection.setVisible(false);
                } else {
                    showAlert("Error", "Gagal menghapus order");
                }
            }
        });
    }
    
    @FXML
    private void handlePrintDetail() {
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Info", "Pilih order terlebih dahulu");
            return;
        }
        
        // Load full order data
        Order fullOrder = orderDAO.getOrderById(selectedOrder.getIdOrder());
        if (fullOrder == null) {
            showAlert("Error", "Gagal memuat detail order");
            return;
        }
        
        // Tampilkan detail dalam dialog print-friendly
        StringBuilder content = new StringBuilder();
        content.append("=========================================\n");
        content.append("           DETAIL ORDER CETAKAN          \n");
        content.append("=========================================\n\n");
        
        content.append("ID ORDER      : #").append(fullOrder.getIdOrder()).append("\n");
        content.append("CUSTOMER      : ").append(fullOrder.getCustomer().getName()).append("\n");
        content.append("EMAIL         : ").append(fullOrder.getCustomer().getEmail()).append("\n");
        content.append("TANGGAL       : ").append(fullOrder.getFormattedTanggal()).append("\n");
        content.append("STATUS        : ").append(fullOrder.getStatusOrder()).append("\n");
        content.append("PAYMENT       : ").append(fullOrder.getPaymentStatus()).append("\n");
        content.append("TOTAL         : Rp ").append(String.format("%,.2f", fullOrder.getTotalHarga())).append("\n");
        content.append("FILE          : ").append(fullOrder.getNamaFile()).append("\n");
        
        content.append("DETAIL PRODUK:\n");
        content.append("-----------------------------------------\n");
        
        List<DetailOrder> details = orderDAO.getOrderDetails(fullOrder.getIdOrder());
        int counter = 1;
        for (DetailOrder detail : details) {
            content.append(counter).append(". ").append(detail.getProduk().getNameProduk()).append("\n");
            content.append("   Jenis    : ").append(detail.getProduk().getJenisCetak()).append("\n");
            content.append("   Ukuran   : ").append(detail.getProduk().getUkuranKertas()).append("\n");
            content.append("   Jumlah   : ").append(detail.getJumlah()).append(" lembar\n");
            content.append("   Warna    : ").append(detail.getWarna() != null ? detail.getWarna() : "-").append("\n");
            content.append("   Subtotal : Rp ").append(String.format("%,.2f", detail.getSubtotal())).append("\n");
            content.append("-----------------------------------------\n");
            counter++;
        }
        
        content.append("\nTOTAL ITEMS: ").append(details.size()).append(" produk\n");
        content.append("=========================================\n");
        content.append("      TERIMA KASIH TELAH BERBELANJA      \n");
        content.append("=========================================");
        
        TextArea textArea = new TextArea(content.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefSize(500, 600);
        textArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detail Order #" + fullOrder.getIdOrder());
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(520, 650);
        alert.showAndWait();
    }
    
    @FXML
    private void handleRefresh() {
        loadOrderData();
        detailSection.setVisible(false);
        showAlert("Info", "Data order telah diperbarui");
    }
    
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/admin/AdminDashboard.fxml")
            );
            Stage stage = (Stage) orderTable.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal kembali ke dashboard");
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}