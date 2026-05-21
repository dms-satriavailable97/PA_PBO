package com.example.pa_pbo.controller;

import com.example.pa_pbo.session.SessionLogin;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class DashboardController {

    @FXML private Label  lblNamaUser;
    @FXML private Button btnLogout;

    @FXML
    public void initialize() {
        lblNamaUser.setText("Login sebagai: "
            + SessionLogin.getAkunAktif().getUsername()
            + " [" + SessionLogin.getAkunAktif().getRole() + "]");
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Logout");
        alert.setHeaderText("Logout");
        alert.setContentText("Apakah Anda yakin ingin logout?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        SessionLogin.logout();
        try {
            var url = getClass().getResource("/com/example/pa_pbo/view/login-view.fxml");
            Stage stage = (Stage) btnLogout.getScene().getWindow();
            stage.setScene(new Scene(new FXMLLoader(url).load(), 560, 380));
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.setTitle("Sistem Penyewaan Alat Camping - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
