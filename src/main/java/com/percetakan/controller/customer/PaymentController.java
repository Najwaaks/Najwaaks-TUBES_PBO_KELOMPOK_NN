package com.percetakan.controller.customer;

import com.percetakan.dao.DatabaseConnection;
import com.percetakan.dao.PaymentDAO;
import com.percetakan.model.Payment;
import com.percetakan.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentController {

    @FXML private Label orderIdLabel;
    @FXML private Label totalHargaLabel;
    @FXML private Label tanggalLabel;
    @FXML private Label statusLabel;
    @FXML private Label fileNameLabel;
    @FXML private Label customerNameLabel;

    @FXML private TextField paymentAmountField;

    private PaymentDAO paymentDAO;
    private int currentOrderId;
    private double orderTotal;
    private Runnable onPaymentSuccess; 

    public PaymentController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.paymentDAO = new PaymentDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method setOnPaymentSuccess di luar constructor
    public void setOnPaymentSuccess(Runnable callback) {
        this.onPaymentSuccess = callback;
    }

    /* ================= SET DATA DARI DASHBOARD ================= */
    public void setOrderData(
            int orderId,
            double totalHarga,
            String tanggal,
            String status,
            String fileName
    ) {
        this.currentOrderId = orderId;
        this.orderTotal = totalHarga;

        orderIdLabel.setText(String.valueOf(orderId));
        totalHargaLabel.setText(String.format("Rp %,.2f", totalHarga));
        tanggalLabel.setText(tanggal);
        statusLabel.setText(status);
        fileNameLabel.setText(fileName);

        if (SessionManager.getInstance().getCurrentCustomer() != null) {
            customerNameLabel.setText(
                "Customer: " +
                SessionManager.getInstance().getCurrentCustomer().getName()
            );
        }
    }

    /* ================= CEK APAKAH SUDAH ADA PAYMENT ================= */
    private boolean paymentExistsForOrder(int orderId) {
        try {
            List<Payment> payments = paymentDAO.getPaymentsByOrder(orderId);
            return !payments.isEmpty(); // Jika sudah ada payment, return true
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ================= PROSES PEMBAYARAN ================= */
    @FXML
    private void handleMakePayment() {

        if (paymentAmountField.getText().isEmpty()) {
            showAlert("Error", "Masukkan jumlah pembayaran");
            return;
        }

        // CEK APAKAH SUDAH ADA PAYMENT UNTUK ORDER INI
        if (paymentExistsForOrder(currentOrderId)) {
            showAlert("Info", "Pembayaran untuk order ini sudah dilakukan");
            return;
        }

        try {
            double paymentAmount = Double.parseDouble(paymentAmountField.getText());

            if (paymentAmount <= 0) {
                showAlert("Error", "Jumlah pembayaran harus lebih dari 0");
                return;
            }

            if (paymentAmount > orderTotal) {
                showAlert("Error", "Jumlah pembayaran melebihi total order");
                return;
            }

            Payment payment = new Payment();
            payment.setIdOrder(currentOrderId);
            payment.setIdCustomer(
                SessionManager.getInstance().getCurrentCustomer().getIdCustomer()
            );
            
            payment.setStatusPayment("SUDAH BAYAR");
            payment.setTanggalPayment(LocalDateTime.now());
            payment.setTotalHarga(paymentAmount);

            boolean success = paymentDAO.createPayment(payment);

            if (success) {
                showAlert("Berhasil", "Pembayaran berhasil disimpan");
                
                // Panggil callback untuk refresh data di dashboard
                if (onPaymentSuccess != null) {
                    onPaymentSuccess.run();
                }
                
                handleBack();
            } else {
                showAlert("Error", "Gagal menyimpan data pembayaran");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Masukkan angka yang valid");
        }
    }

    /* ================= KEMBALI KE DASHBOARD ================= */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/customer/CustomerDashboard.fxml")
            );
            Stage stage = (Stage) orderIdLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Gagal kembali ke dashboard");
        }
    }

    /* ================= ALERT ================= */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}