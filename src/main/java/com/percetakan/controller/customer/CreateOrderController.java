package com.percetakan.controller.customer;

import com.percetakan.dao.DatabaseConnection;
import com.percetakan.dao.OrderDAO;
import com.percetakan.dao.ProdukDAO;
import com.percetakan.model.DetailOrder;
import com.percetakan.model.Order;
import com.percetakan.model.Produk;
import com.percetakan.util.FileUploadUtil;
import com.percetakan.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderController {
    @FXML private ComboBox<Produk> produkComboBox;
    @FXML private TextField jumlahField;
    @FXML private TextField warnaField;
    @FXML private Label hargaLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label totalLabel;
    @FXML private TextArea deskripsiField;
    @FXML private Label fileNameLabel;
    
    @FXML private TableView<DetailOrder> detailTable;
    @FXML private TableColumn<DetailOrder, String> colProduk;
    @FXML private TableColumn<DetailOrder, Integer> colJumlah;
    @FXML private TableColumn<DetailOrder, String> colWarna;
    @FXML private TableColumn<DetailOrder, Double> colSubtotal;
    
    private ProdukDAO produkDAO;
    private OrderDAO orderDAO;
    private ObservableList<DetailOrder> detailList;
    private List<DetailOrder> tempDetails;
    private File selectedFile;
    private double totalHarga;
    
    public CreateOrderController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.produkDAO = new ProdukDAO(dbConnection);
            this.orderDAO = new OrderDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal terhubung ke database");
        }
    }
    
    @FXML
    private void initialize() {
        tempDetails = new ArrayList<>();
        detailList = FXCollections.observableArrayList(tempDetails);
        detailTable.setItems(detailList);
        
        setupTableColumns();
        loadProdukData();
        setupEventHandlers();
    }
    
    private void setupTableColumns() {
        colProduk.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProduk().getNameProduk()));
        colJumlah.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("jumlah"));
        colWarna.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("warna"));
        colSubtotal.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("subtotal"));
    }
    
    private void loadProdukData() {
        List<Produk> produkList = produkDAO.getActiveProduk();
        produkComboBox.setItems(FXCollections.observableArrayList(produkList));
    }
    
    private void setupEventHandlers() {
        produkComboBox.setOnAction(e -> updateHarga());
        jumlahField.textProperty().addListener((observable, oldValue, newValue) -> updateSubtotal());
    }
    
    private void updateHarga() {
        Produk selectedProduk = produkComboBox.getValue();
        if (selectedProduk != null) {
            hargaLabel.setText(String.format("Rp %, .2f", selectedProduk.getHargaPerLembar()));
            updateSubtotal();
        } else {
            hargaLabel.setText("Rp 0");
            subtotalLabel.setText("Rp 0");
        }
    }
    
    private void updateSubtotal() {
        Produk selectedProduk = produkComboBox.getValue();
        if (selectedProduk != null && !jumlahField.getText().isEmpty()) {
            try {
                int jumlah = Integer.parseInt(jumlahField.getText());
                double subtotal = selectedProduk.getHargaPerLembar() * jumlah;
                subtotalLabel.setText(String.format("Rp %, .2f", subtotal));
            } catch (NumberFormatException e) {
                subtotalLabel.setText("Rp 0");
            }
        } else {
            subtotalLabel.setText("Rp 0");
        }
    }
    
    @FXML
    private void handleAddDetail() {
        Produk selectedProduk = produkComboBox.getValue();
        if (selectedProduk == null || jumlahField.getText().isEmpty()) {
            showAlert("Error", "Pilih produk dan isi jumlah");
            return;
        }
        
        try {
            int jumlah = Integer.parseInt(jumlahField.getText());
            if (jumlah <= 0) {
                showAlert("Error", "Jumlah harus lebih dari 0");
                return;
            }
            
            double subtotal = selectedProduk.getHargaPerLembar() * jumlah;
            String warna = warnaField.getText();
            
            DetailOrder detail = new DetailOrder();
            detail.setProduk(selectedProduk);
            detail.setJumlah(jumlah);
            detail.setWarna(warna);
            detail.setSubtotal(subtotal);
            
            tempDetails.add(detail);
            detailList.setAll(tempDetails);
            
            totalHarga += subtotal;
            totalLabel.setText(String.format("Rp %, .2f", totalHarga));
            
            // Reset form
            produkComboBox.setValue(null);
            jumlahField.clear();
            warnaField.clear();
            hargaLabel.setText("Rp 0");
            subtotalLabel.setText("Rp 0");
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Jumlah harus berupa angka");
        }
    }
    
    @FXML
    private void handleRemoveDetail() {
        DetailOrder selectedDetail = detailTable.getSelectionModel().getSelectedItem();
        if (selectedDetail != null) {
            totalHarga -= selectedDetail.getSubtotal();
            tempDetails.remove(selectedDetail);
            detailList.setAll(tempDetails);
            totalLabel.setText(String.format("Rp %, .2f", totalHarga));
        } else {
            showAlert("Error", "Pilih detail yang akan dihapus");
        }
    }
    
    @FXML
    private void handleUploadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File untuk Dicetak");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("All Files", "*.*"),
            new FileChooser.ExtensionFilter("PDF", "*.pdf"),
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"),
            new FileChooser.ExtensionFilter("Documents", "*.doc", "*.docx")
        );
        
        selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            fileNameLabel.setText(selectedFile.getName());
        }
    }
    
    @FXML
    private void handleCreateOrder() {
        if (tempDetails.isEmpty()) {
            showAlert("Error", "Tambahkan minimal satu detail order");
            return;
        }
        
        if (selectedFile == null) {
            showAlert("Error", "Pilih file yang akan dicetak");
            return;
        }
        
        try {
            // Create order
            Order order = new Order();
            order.setCustomer(SessionManager.getInstance().getCurrentCustomer());
            order.setNamaFile(selectedFile.getName());
            order.setTotalPesanan(tempDetails.size());
            order.setTotalHarga(totalHarga);
            
            int orderId = orderDAO.createOrder(order);
            if (orderId == -1) {
                showAlert("Error", "Gagal membuat order");
                return;
            }
            
            // Upload file
            String uploadedFileName = FileUploadUtil.uploadFile(selectedFile, orderId);
            
            // Set order ID for details and add to database
            order.setIdOrder(orderId);
            boolean allDetailsSuccess = true;
            
            for (DetailOrder detail : tempDetails) {
                detail.setOrder(order);
                if (!orderDAO.addDetailOrder(detail)) {
                    allDetailsSuccess = false;
                }
            }
            
            if (allDetailsSuccess) {
                showAlert("Success", "Order berhasil dibuat dengan ID: " + orderId);
                goToDashboard();
            } else {
                showAlert("Warning", "Order dibuat tetapi ada masalah dengan detail order");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleBack() {
        goToDashboard();
    }
    
    private void goToDashboard() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/customer/CustomerDashboard.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) produkComboBox.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(loader.load()));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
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