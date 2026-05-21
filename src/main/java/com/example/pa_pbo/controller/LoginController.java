package com.example.pa_pbo.controller;

import com.example.pa_pbo.model.Akun;
import com.example.pa_pbo.session.DataStore;
import com.example.pa_pbo.session.SessionLogin;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblError;

    @FXML
    private void handleLogin() {

        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        // Cari akun yang cocok
        Akun akunDitemukan = null;
        for (Akun akun : DataStore.daftarAkun) {
            if (akun.getUsername().equals(username)
                    && akun.getPassword().equals(password)) {
                akunDitemukan = akun;
                break;
            }
        }

        if (akunDitemukan == null) {
            lblError.setText("Username atau password salah!");
            return;
        }

        // Simpan sesi login
        SessionLogin.login(akunDitemukan);

        // Buka halaman utama sesuai role
        try {
            String fxmlTujuan;

            if (SessionLogin.isSuperAdmin()) {
                fxmlTujuan = "/com/example/pa_pbo/view/superadmin-view.fxml";
            } else {
                fxmlTujuan = "/com/example/pa_pbo/view/admin-view.fxml";
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlTujuan)
            );

            Stage stage = (Stage) tfUsername.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setResizable(true);  // biar dashboard bisa di-resize
            stage.centerOnScreen();
            stage.setTitle("Sistem Penyewaan Alat Camping - " + akunDitemukan.getRole());

        } catch (Exception e) {
            e.printStackTrace();
            lblError.setText("Gagal membuka halaman.");
        }
    }
}
