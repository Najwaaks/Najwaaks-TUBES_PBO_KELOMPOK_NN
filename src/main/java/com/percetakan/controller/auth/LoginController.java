package com.percetakan.controller.auth;

import com.percetakan.dao.AdminDAO;
import com.percetakan.dao.CustomerDAO;
import com.percetakan.dao.DatabaseConnection;
import com.percetakan.model.Admin;
import com.percetakan.model.Customer;
import com.percetakan.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private CheckBox showPasswordCheck;
    
    private DatabaseConnection dbConnection;
    private CustomerDAO customerDAO;
    private AdminDAO adminDAO;
    
    public LoginController() {
        try {
            this.dbConnection = new DatabaseConnection();
            this.customerDAO = new CustomerDAO(dbConnection);
            this.adminDAO = new AdminDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal terhubung ke database: " + e.getMessage());
        }
    }
    
    @FXML
    private void initialize() {
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.isVisible() ? passwordField.getText() : passwordVisibleField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Username dan password harus diisi");
            return;
        }
        
        try {
            // Coba login sebagai admin terlebih dahulu
            Admin admin = adminDAO.login(username, password);
            if (admin != null) {
                SessionManager.getInstance().loginAdmin(admin);
                showAlert("Success", "Login admin berhasil!");
                loadScene("/fxml/admin/AdminDashboard.fxml");
                return;
            }
            
            // Coba login sebagai customer
            Customer customer = customerDAO.login(username, password);
            if (customer != null) {
                SessionManager.getInstance().loginCustomer(customer);
                showAlert("Success", "Login berhasil! Selamat datang " + customer.getName());
                loadScene("/fxml/customer/CustomerDashboard.fxml");
                return;
            }
            
            showAlert("Error", "Username atau password salah");
            
        } catch (Exception e) {
            showAlert("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }
    
    @FXML
    private void goToRegister() {
        loadScene("/fxml/auth/Register.fxml");
    }
    
    @FXML
    private void togglePasswordVisibility() {
        if (showPasswordCheck.isSelected()) {
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
        } else {
            passwordField.setText(passwordVisibleField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
        }
    }
    
    private void loadScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal memuat halaman: " + e.getMessage());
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