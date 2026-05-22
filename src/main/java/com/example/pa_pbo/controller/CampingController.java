package com.example.pa_pbo.controller;

import com.example.pa_pbo.model.*;
import com.example.pa_pbo.session.DataStore;
import com.example.pa_pbo.session.SessionLogin;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CampingController {

    @FXML private TableView<AlatCamping>            tableSewa;
    @FXML private TableColumn<AlatCamping, String>  colNamaAlat;
    @FXML private TableColumn<AlatCamping, String>  colJenis;
    @FXML private TableColumn<AlatCamping, String>  colPenyewa;
    @FXML private TableColumn<AlatCamping, String>  colTanggal;
    @FXML private TableColumn<AlatCamping, String>  colLamaSewa;
    @FXML private TableColumn<AlatCamping, String>  colStatus;
    @FXML private TableColumn<AlatCamping, Void>    colAksi;

    @FXML private ComboBox<KatalogAlat> cbPilihAlat;
    @FXML private TextField             tfPenyewa;
    @FXML private DatePicker            dpTanggalMulai;
    @FXML private DatePicker            dpTanggalSelesai;
    @FXML private Label                 lblInfoAlat;
    @FXML private Button                btnTambah;
    @FXML private Button                btnBatalEdit;
    @FXML private Label                 lblFormTitle;

    private AlatCamping sedangDiedit = null;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yy");

    @FXML
    public void initialize() {
        cbPilihAlat.setItems(DataStore.katalogAlat);
        cbPilihAlat.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(KatalogAlat item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih dari katalog" : item.toString());
            }
        });
        cbPilihAlat.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(KatalogAlat item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.toString());
            }
        });

        DataStore.katalogAlat.addListener(
            (javafx.collections.ListChangeListener<KatalogAlat>) c -> {
                cbPilihAlat.setItems(null);
                cbPilihAlat.setItems(DataStore.katalogAlat);
            }
        );

        cbPilihAlat.getSelectionModel().selectedItemProperty().addListener(
            (obs, lama, dipilih) -> {
                if (dipilih != null) {
                    lblInfoAlat.setText(dipilih.getJenis() + " | " + dipilih.getSpesifikasi()
                        + " | Rp " + dipilih.getHargaPerHari() + "/hari | Stok: " + dipilih.getStok());
                } else {
                    lblInfoAlat.setText("");
                }
            }
        );

        dpTanggalMulai.setValue(LocalDate.now());
        dpTanggalSelesai.setValue(LocalDate.now().plusDays(1));

        colNamaAlat.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getNamaAlat()));
        colJenis.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getJenis()));
        colPenyewa.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getPenyewa()));
        colTanggal.setCellValueFactory(d -> {
            AlatCamping a = d.getValue();
            String tgl = (a.getTanggalMulai() != null && a.getTanggalSelesai() != null)
                ? a.getTanggalMulai().format(FMT) + " - " + a.getTanggalSelesai().format(FMT) : "-";
            return new javafx.beans.property.SimpleStringProperty(tgl);
        });
        colLamaSewa.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getLamaSewa() + " hari"));
        colStatus.setCellValueFactory(d -> {
            AlatCamping a = d.getValue();
            String status = a.getStatusBatal() ? "Dibatalkan"
                          : a.getStatusKembali() ? "Sudah Kembali"
                          : "Masih Disewa";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                switch (item) {
                    case "Dibatalkan"    -> setStyle("-fx-text-fill:#E63946;-fx-font-weight:bold;");
                    case "Sudah Kembali" -> setStyle("-fx-text-fill:#40916C;-fx-font-weight:bold;");
                    default              -> setStyle("-fx-text-fill:#F4A261;-fx-font-weight:bold;");
                }
            }
        });

        // Aksi column: tombol Edit (via form), Batalkan, Kembali, Hapus, Cetak
        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit    = new Button("✎");
            private final Button btnBatal   = new Button("✕ ");
            private final Button btnKembali = new Button("↩ ");
            private final Button btnHapus   = new Button("🗑");
            private final Button btnCetak   = new Button("🖨");
            private final HBox   box        = new HBox(4, btnEdit, btnBatal, btnKembali, btnHapus, btnCetak);

            {
                btnEdit.setStyle("-fx-background-color:#F4A261;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:2 8 2 8;");
                btnBatal.setStyle("-fx-background-color:#6C757D;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:2 8 2 8;");
                btnKembali.setStyle("-fx-background-color:#3A86FF;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:2 8 2 8;");
                btnHapus.setStyle("-fx-background-color:#E63946;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:2 8 2 8;");
                btnCetak.setStyle("-fx-background-color:#40916C;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-font-weight:bold;-fx-padding:2 8 2 8;");
                box.setAlignment(Pos.CENTER);

                // Edit → isi form atas, ganti mode
                btnEdit.setOnAction(e -> {
                    AlatCamping item = getTableView().getItems().get(getIndex());
                    mulaEdit(item);
                });

                // Batalkan → ubah status jadi "Dibatalkan" (bukan hapus)
                btnBatal.setOnAction(e -> {
                    AlatCamping item = getTableView().getItems().get(getIndex());
                    if (item.getStatusBatal()) { showInfo("Sewa ini sudah dibatalkan."); return; }
                    if (item.getStatusKembali()) { showInfo("Alat sudah dikembalikan, tidak bisa dibatalkan."); return; }
                    if (!konfirmasi("Batalkan sewa ini? Status akan berubah menjadi 'Dibatalkan'.")) return;
                    item.setStatusBatal(true);
                    // Kembalikan stok karena dibatalkan
                    for (KatalogAlat k : DataStore.katalogAlat) {
                        if (k.getNamaAlat().equals(item.getNamaAlat())) {
                            k.tambahStok();
                            DataStore.triggerRefreshKatalog.set(!DataStore.triggerRefreshKatalog.get());
                            break;
                        }
                    }
                    getTableView().refresh();
                    cbPilihAlat.setItems(null);
                    cbPilihAlat.setItems(DataStore.katalogAlat);
                });

                // Kembali → tandai sudah dikembalikan
                btnKembali.setOnAction(e -> {
                    AlatCamping item = getTableView().getItems().get(getIndex());
                    if (item.getStatusKembali()) { showInfo("Alat ini sudah ditandai kembali."); return; }
                    if (item.getStatusBatal()) { showInfo("Sewa ini sudah dibatalkan."); return; }
                    if (!konfirmasi("Tandai alat ini sudah dikembalikan?")) return;
                    item.setStatusKembali(true);
                    for (KatalogAlat k : DataStore.katalogAlat) {
                        if (k.getNamaAlat().equals(item.getNamaAlat())) {
                            k.tambahStok();
                            DataStore.triggerRefreshKatalog.set(!DataStore.triggerRefreshKatalog.get());
                            break;
                        }
                    }
                    getTableView().refresh();
                    cbPilihAlat.setItems(null);
                    cbPilihAlat.setItems(DataStore.katalogAlat);
                });

                // Hapus → benar-benar hapus dari list
                btnHapus.setOnAction(e -> {
                    AlatCamping item = getTableView().getItems().get(getIndex());
                    if (!konfirmasi("Hapus data sewa ini secara permanen?")) return;
                    if (item.equals(sedangDiedit)) batalEdit();
                    DataStore.daftarSewa.remove(item);
                });

                btnCetak.setOnAction(e -> {
                    AlatCamping item = getTableView().getItems().get(getIndex());
                    cetakStruk(item);
                });
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        tableSewa.setItems(DataStore.daftarSewa);
        btnBatalEdit.setVisible(false);
        btnBatalEdit.setManaged(false);
    }

    private void mulaEdit(AlatCamping item) {
        sedangDiedit = item;
        // Cari KatalogAlat yang cocok
        for (KatalogAlat k : DataStore.katalogAlat) {
            if (k.getNamaAlat().equals(item.getNamaAlat())) {
                cbPilihAlat.setValue(k); break;
            }
        }
        tfPenyewa.setText(item.getPenyewa());
        dpTanggalMulai.setValue(item.getTanggalMulai() != null ? item.getTanggalMulai() : LocalDate.now());
        dpTanggalSelesai.setValue(item.getTanggalSelesai() != null ? item.getTanggalSelesai() : LocalDate.now().plusDays(1));
        lblFormTitle.setText("Edit Sewa  ·  " + item.getNamaAlat());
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
        KatalogAlat alatDipilih = cbPilihAlat.getValue();
        String penyewa   = tfPenyewa.getText().trim();
        LocalDate mulai  = dpTanggalMulai.getValue();
        LocalDate selesai= dpTanggalSelesai.getValue();

        if (alatDipilih == null || penyewa.isEmpty()) {
            showError("Pilih alat dan isi nama penyewa!"); return;
        }
        if (mulai == null || selesai == null || !selesai.isAfter(mulai)) {
            showError("Tanggal selesai harus setelah tanggal mulai!"); return;
        }

        if (sedangDiedit != null) {
            // Simpan hasil edit
            sedangDiedit.setNamaAlat(alatDipilih.getNamaAlat());
            sedangDiedit.setPenyewa(penyewa);
            sedangDiedit.setTanggalMulai(mulai);
            sedangDiedit.setTanggalSelesai(selesai);
            tableSewa.refresh();
            batalEdit();
        } else {
            if (alatDipilih.getStok() <= 0) {
                showError("Stok " + alatDipilih.getNamaAlat() + " sudah habis!"); return;
            }
            AlatCamping sewaBaru = buatObjekSewa(alatDipilih, penyewa, mulai, selesai);
            alatDipilih.kurangiStok();
            DataStore.daftarSewa.add(sewaBaru);
            DataStore.triggerRefreshKatalog.set(!DataStore.triggerRefreshKatalog.get());
            cbPilihAlat.setItems(null);
            cbPilihAlat.setItems(DataStore.katalogAlat);
            clearForm();
        }
    }

    @FXML
    private void handleBatalEdit() {
        batalEdit();
    }

    @FXML
    private void handleInfoSyarat() {
        KatalogAlat dipilih = cbPilihAlat.getValue();
        if (dipilih == null) { showError("Pilih alat dulu!"); return; }
        AlatCamping contoh = buatObjekSewa(dipilih, "-", LocalDate.now(), LocalDate.now().plusDays(1));
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Syarat & Ketentuan Sewa");
        info.setHeaderText(dipilih.getNamaAlat());
        info.setContentText("SYARAT PINJAM:\n" + contoh.syaratPinjam()
            + "\n\nCARA PERAWATAN:\n" + contoh.caraPerawatan()
            + "\n\nKETENTUAN DENDA:\n" + contoh.dendaKerusakan());
        info.showAndWait();
    }

    private void cetakStruk(AlatCamping a) {
        String tgl = (a.getTanggalMulai() != null && a.getTanggalSelesai() != null)
            ? a.getTanggalMulai().format(FMT) + " s/d " + a.getTanggalSelesai().format(FMT) : "-";
        int harga = 0;
        for (KatalogAlat k : DataStore.katalogAlat)
            if (k.getNamaAlat().equals(a.getNamaAlat())) { harga = k.getHargaPerHari(); break; }
        int total = harga * a.getLamaSewa();
        String status = a.getStatusBatal() ? "DIBATALKAN" : a.getStatusKembali() ? "SUDAH KEMBALI" : "AKTIF";
        String struk =
            "╔══════════════════════════════════╗\n" +
            "║   STRUK PENYEWAAN ALAT CAMPING   ║\n" +
            "╠══════════════════════════════════╣\n" +
            "║ Nama Alat : " + padRight(a.getNamaAlat(), 22) + "║\n" +
            "║ Jenis     : " + padRight(a.getJenis(), 22)    + "║\n" +
            "║ Penyewa   : " + padRight(a.getPenyewa(), 22)  + "║\n" +
            "║ Tanggal   : " + padRight(tgl, 22)             + "║\n" +
            "║ Lama Sewa : " + padRight(a.getLamaSewa()+" hari", 22) + "║\n" +
            "║ Harga/Hari: " + padRight("Rp "+harga, 22)     + "║\n" +
            "╠══════════════════════════════════╣\n" +
            "║ TOTAL     : " + padRight("Rp "+total, 22)     + "║\n" +
            "║ Status    : " + padRight(status, 22)           + "║\n" +
            "╚══════════════════════════════════╝";
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Struk Penyewaan");
        alert.setHeaderText("Cetak Struk");
        TextArea ta = new TextArea(struk);
        ta.setEditable(false);
        ta.setFont(Font.font("Monospace", FontWeight.NORMAL, 12));
        ta.setPrefSize(400, 280);
        alert.getDialogPane().setContent(ta);
        alert.showAndWait();
    }

    private String padRight(String s, int n) {
        if (s == null) s = "";
        if (s.length() > n) s = s.substring(0, n);
        return String.format("%-" + n + "s", s);
    }

    private AlatCamping buatObjekSewa(KatalogAlat k, String penyewa, LocalDate mulai, LocalDate selesai) {
        String spek = k.getSpesifikasi(), nama = k.getNamaAlat();
        switch (k.getJenis()) {
            case "Tenda":   return new Tenda(nama, penyewa, mulai, selesai, ambilAngka(spek));
            case "Carrier": return new Carrier(nama, penyewa, mulai, selesai, ambilAngka(spek));
            default:        return new SleepingBag(nama, penyewa, mulai, selesai, spek);
        }
    }

    private int ambilAngka(String teks) {
        try { return Integer.parseInt(teks.replaceAll("[^0-9]", "").trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private void clearForm() {
        cbPilihAlat.setValue(null);
        tfPenyewa.clear();
        dpTanggalMulai.setValue(LocalDate.now());
        dpTanggalSelesai.setValue(LocalDate.now().plusDays(1));
        lblInfoAlat.setText("");
    }

    private boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText("Konfirmasi"); a.setContentText(pesan);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showError(String pesan) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setHeaderText(null); a.setContentText(pesan); a.showAndWait();
    }

    private void showInfo(String pesan) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setHeaderText(null); a.setContentText(pesan); a.showAndWait();
    }
}
