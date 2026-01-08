package com.percetakan.controller.admin;

import com.percetakan.dao.DatabaseConnection;
import com.percetakan.dao.ProdukDAO;
import com.percetakan.model.Produk;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

//class
public class ProdukManagementController {
    @FXML private TableView<Produk> produkTable;
    @FXML private TableColumn<Produk, Integer> colId;
    @FXML private TableColumn<Produk, String> colNama;
    @FXML private TableColumn<Produk, String> colJenis;
    @FXML private TableColumn<Produk, String> colUkuran;
    @FXML private TableColumn<Produk, Double> colHarga;
    @FXML private TableColumn<Produk, Boolean> colStatus;
    
    @FXML private TextField namaField;
    @FXML private TextField jenisField;
    @FXML private TextField ukuranField;
    @FXML private TextField hargaField;
    @FXML private TextArea deskripsiField;
    @FXML private CheckBox statusCheck;
    
    //composition
    private ProdukDAO produkDAO;
    private ObservableList<Produk> produkList;
    
    //constructor
    public ProdukManagementController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.produkDAO = new ProdukDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal terhubung ke database");
        }
    }
    
    @FXML
    private void initialize() {
        setupTableColumns();
        loadProdukData();
    }
    
    private void setupTableColumns() { //abstract
        colId.setCellValueFactory(new PropertyValueFactory<>("idProduk"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nameProduk"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisCetak"));
        colUkuran.setCellValueFactory(new PropertyValueFactory<>("ukuranKertas"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("hargaPerLembar"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Polymorphsim
        colStatus.setCellFactory(column -> new TableCell<Produk, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "Aktif" : "Nonaktif");
                }
            }
        });
    }
    
    private void loadProdukData() { //abstract
        produkList = FXCollections.observableArrayList(produkDAO.getAllProduk());
        produkTable.setItems(produkList);
    }
    
    @FXML
    private void handleAddProduk() { //abstract
        if (validateInput()) {
            Produk produk = new Produk();
            produk.setNameProduk(namaField.getText());
            produk.setJenisCetak(jenisField.getText());
            produk.setUkuranKertas(ukuranField.getText());
            produk.setHargaPerLembar(Double.parseDouble(hargaField.getText()));
            produk.setDeskripsi(deskripsiField.getText());
            produk.setStatus(statusCheck.isSelected());
            
            boolean success = produkDAO.addProduk(produk);
            if (success) {
                showAlert("Success", "Produk berhasil ditambahkan");
                clearForm();
                loadProdukData();
            } else {
                showAlert("Error", "Gagal menambah produk");
            }
        }
    }
    
    @FXML
    private void handleUpdateProduk() { //abstract
        Produk selectedProduk = produkTable.getSelectionModel().getSelectedItem();
        if (selectedProduk == null) {
            showAlert("Error", "Pilih produk yang akan diupdate");
            return;
        }
        
        if (validateInput()) {
            selectedProduk.setNameProduk(namaField.getText());
            selectedProduk.setJenisCetak(jenisField.getText());
            selectedProduk.setUkuranKertas(ukuranField.getText());
            selectedProduk.setHargaPerLembar(Double.parseDouble(hargaField.getText()));
            selectedProduk.setDeskripsi(deskripsiField.getText());
            selectedProduk.setStatus(statusCheck.isSelected());
            
            boolean success = produkDAO.updateProduk(selectedProduk);
            if (success) {
                showAlert("Success", "Produk berhasil diupdate");
                clearForm();
                loadProdukData();
            } else {
                showAlert("Error", "Gagal mengupdate produk");
            }
        }
    }
    
    @FXML
    private void handleDeleteProduk() { //abstract
        Produk selectedProduk = produkTable.getSelectionModel().getSelectedItem();
        if (selectedProduk == null) {
            showAlert("Error", "Pilih produk yang akan dihapus");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Yakin ingin menghapus produk " + selectedProduk.getNameProduk() + "?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = produkDAO.setStatus(selectedProduk.getIdProduk(), false);
                if (success) {
                    showAlert("Success", "Produk berhasil dinonaktifkan");
                    loadProdukData();
                } else {
                    showAlert("Error", "Gagal menonaktifkan produk");
                }
            }
        });
    }
    
    @FXML
    private void handleTableClick() {
        Produk selectedProduk = produkTable.getSelectionModel().getSelectedItem();
        if (selectedProduk != null) {
            namaField.setText(selectedProduk.getNameProduk());
            jenisField.setText(selectedProduk.getJenisCetak());
            ukuranField.setText(selectedProduk.getUkuranKertas());
            hargaField.setText(String.valueOf(selectedProduk.getHargaPerLembar()));
            deskripsiField.setText(selectedProduk.getDeskripsi());
            statusCheck.setSelected(selectedProduk.isStatus());
        }
    }
    
    @FXML
    private void handleBack() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/admin/AdminDashboard.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) produkTable.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(loader.load()));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private boolean validateInput() { //abstract
        if (namaField.getText().isEmpty() || jenisField.getText().isEmpty() || 
            ukuranField.getText().isEmpty() || hargaField.getText().isEmpty()) {
            showAlert("Error", "Semua field harus diisi");
            return false;
        }
        
        try {
            Double.parseDouble(hargaField.getText());
        } catch (NumberFormatException e) {
            showAlert("Error", "Harga harus berupa angka");
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        namaField.clear();
        jenisField.clear();
        ukuranField.clear();
        hargaField.clear();
        deskripsiField.clear();
        statusCheck.setSelected(true);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}