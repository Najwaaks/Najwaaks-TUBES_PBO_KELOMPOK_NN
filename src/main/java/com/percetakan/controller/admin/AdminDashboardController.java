package com.percetakan.controller.admin;

import com.percetakan.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// visibility
public class AdminDashboardController {
    @FXML private Label welcomeLabel;
    
    @FXML
    private void initialize() {
        // Format tanggal Indonesia
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));
        String tanggalHariIni = LocalDate.now().format(formatter).toUpperCase();
        
        // Set welcome message dengan tanggal
        welcomeLabel.setText("     --- Printify ---\n" + tanggalHariIni);
    }
    
    @FXML
    private void goToProdukManagement() {
        loadScene("/fxml/admin/ProdukManagement.fxml");
    }
    
    @FXML
    private void goToOrderManagement() {
        loadScene("/fxml/admin/OrderManagement.fxml");
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadScene("/fxml/auth/Login.fxml");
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