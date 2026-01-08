package com.percetakan.controller.auth;

import com.percetakan.dao.CustomerDAO;
import com.percetakan.dao.DatabaseConnection;
import com.percetakan.model.Customer;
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

public class RegisterController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField passwordVisibleField;
    @FXML private TextField confirmPasswordVisibleField;
    @FXML private CheckBox showPasswordCheck;
    
    private CustomerDAO customerDAO;
    
    public RegisterController() {
        try {
            DatabaseConnection dbConnection = new DatabaseConnection();
            this.customerDAO = new CustomerDAO(dbConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal terhubung ke database: " + e.getMessage());
        }
    }
    
    @FXML
    private void initialize() {
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
        confirmPasswordVisibleField.setVisible(false);
        confirmPasswordVisibleField.setManaged(false);
    }
    
    @FXML
    private void handleRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.isVisible() ? passwordField.getText() : passwordVisibleField.getText();
        String confirmPassword = confirmPasswordField.isVisible() ? confirmPasswordField.getText() : confirmPasswordVisibleField.getText();
        
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Semua field harus diisi");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showAlert("Error", "Password dan konfirmasi password tidak cocok");
            return;
        }
        
        if (password.length() < 6) {
            showAlert("Error", "Password minimal 6 karakter");
            return;
        }
        
        try {
            Customer customer = new Customer();
            customer.setName(name);
            customer.setEmail(email);
            customer.setPassword(password);
            
            boolean success = customerDAO.register(customer);
            if (success) {
                showAlert("Success", "Registrasi berhasil! Silakan login.");
                goToLogin();
            } else {
                showAlert("Error", "Registrasi gagal");
            }
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }
    
    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/Login.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void togglePasswordVisibility() {
        if (showPasswordCheck.isSelected()) {
            // Show passwords
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            
            confirmPasswordVisibleField.setText(confirmPasswordField.getText());
            confirmPasswordVisibleField.setVisible(true);
            confirmPasswordVisibleField.setManaged(true);
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);
        } else {
            // Hide passwords
            passwordField.setText(passwordVisibleField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            
            confirmPasswordField.setText(confirmPasswordVisibleField.getText());
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);
            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);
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