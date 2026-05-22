package com.example.pa_pbo.controller;

import com.example.pa_pbo.model.KatalogAlat;
import com.example.pa_pbo.session.DataStore;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class KatalogController {

    @FXML private TableView<KatalogAlat>            tableKatalog;
    @FXML private TableColumn<KatalogAlat, String>  colNama;
    @FXML private TableColumn<KatalogAlat, String>  colJenis;
    @FXML private TableColumn<KatalogAlat, String>  colSpesifikasi;
    @FXML private TableColumn<KatalogAlat, Integer> colHarga;
    @FXML private TableColumn<KatalogAlat, String>  colStatus;
    @FXML private TableColumn<KatalogAlat, Integer> colStok;
    @FXML private TableColumn<KatalogAlat, Void>    colAksi;

    @FXML private TextField        tfNama;
    @FXML private ComboBox<String> cbJenis;
    @FXML private TextField        tfSpesifikasi;
    @FXML private TextField        tfHarga;
    @FXML private Button        btnBatalEdit;
    @FXML private TextField        tfStok;
    @FXML private Button           btnTambah;
    @FXML private Label            lblFormTitle;

    // Item yang sedang diedit (null = mode tambah)
    private KatalogAlat sedangDiedit = null;

    @FXML
    public void initialize() {
        cbJenis.getItems().addAll("Tenda", "Carrier", "Sleeping Bag");
        cbJenis.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih Jenis" : item);
                setStyle("-fx-text-fill: " + (item == null ? "#888" : "#222") + ";");
            }
        });

        colNama.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getNamaAlat()));
        colJenis.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getJenis()));
        colSpesifikasi.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getSpesifikasi()));
        colHarga.setCellValueFactory(d ->
            new javafx.beans.property.SimpleObjectProperty<>(d.getValue().getHargaPerHari()));
        colStatus.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().isTersedia() ? "Tersedia" : "Habis"));
        colStok.setCellValueFactory(d ->
            new javafx.beans.property.SimpleObjectProperty<>(d.getValue().getStok()));

        // Aksi column: tombol Edit & Hapus per baris
        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit  = new Button("✎ ");
            private final Button btnHapus = new Button("✕ ");
            private final HBox   box      = new HBox(6, btnEdit, btnHapus);

            {
                btnEdit.setStyle("-fx-background-color:#F4A261;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:3 10 3 10;");
                btnHapus.setStyle("-fx-background-color:#E63946;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:3 10 3 10;");
                box.setAlignment(Pos.CENTER);

                // Edit → isi form, ganti mode
                btnEdit.setOnAction(e -> {
                    KatalogAlat item = getTableView().getItems().get(getIndex());
                    mulaEdit(item);
                });

                btnHapus.setOnAction(e -> {
                    KatalogAlat item = getTableView().getItems().get(getIndex());
                    if (!konfirmasi("Hapus alat \"" + item.getNamaAlat() + "\"?")) return;
                    // Kalau lagi edit item ini, batal edit dulu
                    if (item.equals(sedangDiedit)) batalEdit();
                    DataStore.katalogAlat.remove(item);
                });
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        tableKatalog.setItems(DataStore.katalogAlat);
        DataStore.katalogAlat.addListener(
            (javafx.collections.ListChangeListener<KatalogAlat>) c -> tableKatalog.refresh());
        DataStore.triggerRefreshKatalog.addListener((obs, lama, baru) -> tableKatalog.refresh());

        btnBatalEdit.setVisible(false);
        btnBatalEdit.setManaged(false);

    }

    // Isi form dan masuk mode edit
    private void mulaEdit(KatalogAlat item) {
        sedangDiedit = item;
        tfNama.setText(item.getNamaAlat());
        cbJenis.setValue(item.getJenis());
        tfSpesifikasi.setText(item.getSpesifikasi());
        tfHarga.setText(String.valueOf(item.getHargaPerHari()));
        tfStok.setText(String.valueOf(item.getStok()));
        // Ubah tampilan form ke mode edit
        lblFormTitle.setText("Edit Alat  ·  " + item.getNamaAlat());
        btnTambah.setText("💾  Simpan Edit");
        btnTambah.setStyle("-fx-background-color:#F4A261;-fx-text-fill:white;-fx-font-weight:bold;" +
                           "-fx-background-radius:7;-fx-padding:7 16 7 16;-fx-cursor:hand;-fx-pref-height:34;");

        btnBatalEdit.setVisible(true);
        btnBatalEdit.setManaged(true);
    }

    private void batalEdit() {
        sedangDiedit = null;
        lblFormTitle.setText("Form Penyewaan");
        btnTambah.setText("✚  Tambah Sewa");
        btnTambah.setStyle("");
        btnTambah.getStyleClass().setAll("button", "btn-primary");
        btnBatalEdit.setVisible(false);
        btnBatalEdit.setManaged(false);
        clearForm();
    }

    @FXML
    private void handleTambah() {
        String nama  = tfNama.getText().trim();
        String jenis = cbJenis.getValue();
        String spek  = tfSpesifikasi.getText().trim();

        if (nama.isEmpty() || jenis == null || spek.isEmpty()) {
            showError("Semua kolom harus diisi!"); return;
        }

        try {
            int harga = Integer.parseInt(tfHarga.getText().trim());
            int stok  = Integer.parseInt(tfStok.getText().trim());
            if (stok < 0) { showError("Stok tidak boleh negatif!"); return; }

            if (sedangDiedit != null) {
                // Mode edit: simpan ke objek yang ada
                sedangDiedit.setNamaAlat(nama);
                sedangDiedit.setJenis(jenis);
                sedangDiedit.setSpesifikasi(spek);
                sedangDiedit.setHargaPerHari(harga);
                sedangDiedit.setStok(stok);
                tableKatalog.refresh();
                DataStore.triggerRefreshKatalog.set(!DataStore.triggerRefreshKatalog.get());
                batalEdit();
            } else {
                // Mode tambah
                DataStore.katalogAlat.add(new KatalogAlat(nama, jenis, spek, harga, stok));
                clearForm();
            }
        } catch (NumberFormatException e) {
            showError("Harga dan stok harus berupa angka!");
        }
    }

    @FXML
    private void handleBatalEdit() {
        batalEdit();
    }

    private void clearForm() {
        tfNama.clear(); tfSpesifikasi.clear(); tfHarga.clear(); tfStok.clear();
        cbJenis.setValue(null);
        tableKatalog.getSelectionModel().clearSelection();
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
