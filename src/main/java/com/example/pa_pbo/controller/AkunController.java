package com.example.pa_pbo.controller;

import com.example.pa_pbo.model.Akun;
import com.example.pa_pbo.session.DataStore;
import com.example.pa_pbo.session.SessionLogin;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class AkunController {

    @FXML private TableView<Akun>           tableAkun;
    @FXML private TableColumn<Akun, String> colUsername;
    @FXML private TableColumn<Akun, String> colRole;
    @FXML private TableColumn<Akun, Void>   colAksi;

    @FXML private TextField        tfUsername;
    @FXML private PasswordField    pfPassword;
    @FXML private ComboBox<String> cbRole;
    @FXML private Button           btnTambah;
    @FXML private Button           btnBatalEdit;
    @FXML private Label            lblFormTitle;

    private static final String DEFAULT_SUPERADMIN = "superadmin";
    private Akun sedangDiedit = null;

    @FXML
    public void initialize() {
        cbRole.getItems().addAll("ADMIN", "SUPER_ADMIN");
        cbRole.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih Role" : item);
                setStyle("-fx-text-fill: " + (item == null ? "#888" : "#222") + ";");
            }
        });

        colUsername.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getUsername()));
        colRole.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getRole()));

        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit  = new Button("✎ ");
            private final Button btnHapus = new Button("✕ ");
            private final HBox   box      = new HBox(6, btnEdit, btnHapus);

            {
                btnEdit.setStyle("-fx-background-color:#F4A261;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:3 10 3 10;");
                btnHapus.setStyle("-fx-background-color:#E63946;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:3 10 3 10;");
                box.setAlignment(Pos.CENTER);

                btnEdit.setOnAction(e -> {
                    Akun item = getTableView().getItems().get(getIndex());
                    if (isProtectedSuperadmin(item)) {
                        showError("Akun superadmin default tidak bisa diedit!"); return;
                    }
                    mulaEdit(item);
                });

                btnHapus.setOnAction(e -> {
                    Akun item = getTableView().getItems().get(getIndex());
                    if (isProtectedSuperadmin(item)) {
                        showError("Akun superadmin default tidak bisa dihapus!"); return;
                    }
                    if (item.getUsername().equals(SessionLogin.getAkunAktif().getUsername())) {
                        showError("Tidak bisa menghapus akun sendiri!"); return;
                    }
                    if (!konfirmasi("Hapus akun \"" + item.getUsername() + "\"?")) return;
                    if (item.equals(sedangDiedit)) batalEdit();
                    DataStore.daftarAkun.remove(item);
                });
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        tableAkun.setItems(DataStore.daftarAkun);
        // Sembunyikan tombol batal edit di awal
        btnBatalEdit.setVisible(false);
        btnBatalEdit.setManaged(false);
    }

    private void mulaEdit(Akun item) {
        sedangDiedit = item;
        tfUsername.setText(item.getUsername());
        pfPassword.setText(item.getPassword());
        cbRole.setValue(item.getRole());
        lblFormTitle.setText("Edit Akun  ·  " + item.getUsername());
        btnTambah.setText("💾  Simpan Edit");
        btnTambah.setStyle("-fx-background-color:#F4A261;-fx-text-fill:white;-fx-font-weight:bold;" +
                           "-fx-background-radius:7;-fx-padding:7 16 7 16;-fx-cursor:hand;-fx-pref-height:34;");
        btnBatalEdit.setVisible(true);
        btnBatalEdit.setManaged(true);
    }

    private void batalEdit() {
        sedangDiedit = null;
        lblFormTitle.setText("Tambah Akun");
        btnTambah.setText("✚  Tambah");
        btnTambah.setStyle("");
        btnTambah.getStyleClass().setAll("button", "btn-primary");
        btnBatalEdit.setVisible(false);
        btnBatalEdit.setManaged(false);
        clearForm();
    }

    @FXML
    private void handleTambah() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        String role     = cbRole.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showError("Semua kolom harus diisi!"); return;
        }

        if (sedangDiedit != null) {
            // Mode edit
            // Cek duplikat username kecuali diri sendiri
            for (Akun a : DataStore.daftarAkun) {
                if (!a.equals(sedangDiedit) && a.getUsername().equals(username)) {
                    showError("Username sudah digunakan!"); return;
                }
            }
            sedangDiedit.setUsername(username);
            sedangDiedit.setPassword(password);
            sedangDiedit.setRole(role);
            tableAkun.refresh();
            batalEdit();
        } else {
            // Mode tambah
            for (Akun a : DataStore.daftarAkun) {
                if (a.getUsername().equals(username)) { showError("Username sudah digunakan!"); return; }
            }
            DataStore.daftarAkun.add(new Akun(username, password, role));
            clearForm();
        }
    }

    @FXML
    private void handleBatalEdit() {
        batalEdit();
    }

    private boolean isProtectedSuperadmin(Akun akun) {
        return akun.getUsername().equals(DEFAULT_SUPERADMIN) && akun.getRole().equals("SUPER_ADMIN");
    }

    private void clearForm() {
        tfUsername.clear(); pfPassword.clear(); cbRole.setValue(null);
        tableAkun.getSelectionModel().clearSelection();
    }

    private boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText("Konfirmasi"); a.setContentText(pesan);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showError(String pesan) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null); a.setContentText(pesan); a.showAndWait();
    }
}
