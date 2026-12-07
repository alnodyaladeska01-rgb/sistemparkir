import java.time.LocalDate;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class DashboardController {

    @FXML private ComboBox<String> cbJenis;
    @FXML private TextField tfPlat;
    @FXML private TextField tfMerk;
    @FXML private TextField tfJam;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taKeterangan;
    @FXML private CheckBox chkBox;
    @FXML private RadioButton rbCash;
    @FXML private RadioButton rbQris;

    @FXML private TextField tfCari;
    @FXML private ListView<String> listKendaraan;

    @FXML private Label lblTotal;
    @FXML private Label lblStatus;
    @FXML private Label lblValidasi;

    private Stage stage;

    private final ObservableList<String> dataTampilan =
            FXCollections.observableArrayList();

    private ToggleGroup grupPembayaran;

    // Objek transaksi parkir
    private final TransaksiParkir transaksi =
            new TransaksiParkir();

    @FXML
    public void initialize() {

        cbJenis.getItems().setAll(
                "Mobil", "Motor", "Truk");

        grupPembayaran = new ToggleGroup();

        rbCash.setToggleGroup(grupPembayaran);
        rbQris.setToggleGroup(grupPembayaran);

        dpTanggal.setValue(LocalDate.now());

        chkBox.setDisable(true);

        cbJenis.setOnAction(event -> {

            boolean motor =
                    "Motor".equals(cbJenis.getValue());

            chkBox.setDisable(!motor);

            if (!motor) {
                chkBox.setSelected(false);
            }
        });

        listKendaraan.setItems(dataTampilan);

        refreshDaftar();

        tfPlat.setOnKeyPressed(event -> {

            if (event.getCode().toString().equals("ENTER")) {
                tfMerk.requestFocus();
                event.consume();
            }
        });

        lblStatus.setText("Dashboard berhasil dimuat.");
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    // MENAMPILKAN DATA KENDARAAN
    private void refreshDaftar() {

        dataTampilan.clear();

        for (Kendaraan k :
                SistemParkirFXApp.sistem.getDaftarParkir()) {

            dataTampilan.add(
                    k.getNomorPlat() + " | "
                    + k.getMerk() + " | "
                    + k.getClass().getSimpleName());
        }

        lblTotal.setText(
                String.valueOf(
                        SistemParkirFXApp.sistem
                                .getJumlahKendaraan()));
    }

    // VALIDASI DAN TAMBAH KENDARAAN
    @FXML
    private void handleTambah(ActionEvent event) {

        resetValidasi();

        try {

            String jenis = cbJenis.getValue();

            String plat = tfPlat.getText()
                    .trim().toUpperCase();

            String merk = tfMerk.getText().trim();

            String jamText = tfJam.getText().trim();

            LocalDate tanggal = dpTanggal.getValue();

            if (jenis == null || plat.isEmpty()
                    || merk.isEmpty() || jamText.isEmpty()
                    || tanggal == null) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib harus diisi.");
            }

            // Validasi nomor plat
            if (!plat.matches(
                    "^[A-Z]{1,2}\\s?\\d{1,4}\\s?[A-Z]{1,3}$")) {

                tfPlat.setStyle("-fx-border-color: red;");

                throw new IllegalArgumentException(
                        "Format plat tidak valid. Contoh: BE1234AA.");
            }

            // Validasi jam masuk
            int jam = Integer.parseInt(jamText);

            if (jam < 0 || jam > 23) {

                tfJam.setStyle("-fx-border-color: red;");

                throw new IllegalArgumentException(
                        "Jam masuk harus antara 0 sampai 23.");
            }

            // Validasi tanggal
            if (tanggal.isAfter(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "Tanggal masuk tidak boleh di masa depan.");
            }

            // Validasi duplikasi plat
            for (Kendaraan k :
                    SistemParkirFXApp.sistem.getDaftarParkir()) {

                if (k.getNomorPlat().equalsIgnoreCase(plat)) {

                    tfPlat.setStyle("-fx-border-color: red;");

                    throw new IllegalArgumentException(
                            "Nomor plat sudah terdaftar.");
                }
            }

            // Validasi pembayaran
            if (grupPembayaran.getSelectedToggle() == null) {

                throw new IllegalArgumentException(
                        "Pilih metode pembayaran Cash atau QRIS.");
            }

            Kendaraan kendaraan;

            if (jenis.equals("Mobil")) {

                kendaraan = new Mobil(
                        plat, merk, jam, 4);

            } else if (jenis.equals("Motor")) {

                kendaraan = new Motor(
                        plat, merk, jam,
                        chkBox.isSelected());

            } else {

                kendaraan = new Truk(
                        plat, merk, jam, 6);
            }

            SistemParkirFXApp.sistem
                    .tambahKendaraan(kendaraan);

            String pembayaran = rbCash.isSelected()
                    ? "Cash" : "QRIS";

            SistemParkirFXApp.sistem.catatLog(
                    "Kendaraan ditambahkan: " + plat
                    + " | Tanggal: " + tanggal
                    + " | Pembayaran: " + pembayaran
                    + " | Keterangan: "
                    + taKeterangan.getText());

            refreshDaftar();

            lblValidasi.setStyle(
                    "-fx-text-fill: green;");

            lblValidasi.setText(
                    "Kendaraan berhasil ditambahkan.");

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Data kendaraan berhasil disimpan.");

            bersihkanForm();

        } catch (NumberFormatException e) {

            lblValidasi.setStyle(
                    "-fx-text-fill: red;");

            lblValidasi.setText(
                    "Jam masuk harus berupa angka.");

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Input",
                    "Jam masuk harus berupa angka.");

        } catch (IllegalArgumentException e) {

            lblValidasi.setStyle(
                    "-fx-text-fill: red;");

            lblValidasi.setText(e.getMessage());

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Validasi Gagal",
                    e.getMessage());

        } catch (Exception e) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Terjadi kesalahan: " + e.getMessage());

            e.printStackTrace();
        }
    }

    // RESET VALIDASI
    private void resetValidasi() {

        tfPlat.setStyle("");
        tfJam.setStyle("");

        lblValidasi.setStyle(
                "-fx-text-fill: #52665C;");

        lblValidasi.setText("");
    }

    // BERSIHKAN FORM
    private void bersihkanForm() {

        cbJenis.setValue(null);

        tfPlat.clear();
        tfMerk.clear();
        tfJam.clear();

        dpTanggal.setValue(LocalDate.now());

        taKeterangan.clear();

        chkBox.setSelected(false);
        chkBox.setDisable(true);

        grupPembayaran.selectToggle(null);
    }

    @FXML
    private void handleBersihkan(ActionEvent event) {

        bersihkanForm();
        resetValidasi();

        lblStatus.setText(
                "Form berhasil dibersihkan.");
    }

    // LIVE SEARCH
    @FXML
    private void handleSearchKey(KeyEvent event) {

        String kataKunci = tfCari.getText()
                .trim().toLowerCase();

        dataTampilan.clear();

        for (Kendaraan k :
                SistemParkirFXApp.sistem.getDaftarParkir()) {

            String informasi =
                    k.getNomorPlat() + " | "
                    + k.getMerk() + " | "
                    + k.getClass().getSimpleName();

            if (informasi.toLowerCase()
                    .contains(kataKunci)) {

                dataTampilan.add(informasi);
            }
        }

        lblStatus.setText(
                "Hasil pencarian: "
                + dataTampilan.size()
                + " kendaraan.");
    }

    // DOUBLE CLICK DETAIL KENDARAAN
    @FXML
    private void handleListMouse(MouseEvent event) {

        String terpilih = listKendaraan
                .getSelectionModel()
                .getSelectedItem();

        if (terpilih == null) {
            return;
        }

        if (event.getClickCount() == 2) {

            String plat = terpilih
                    .split("\\|")[0].trim();

            try {

                Kendaraan k =
                        SistemParkirFXApp.sistem
                                .cariKendaraan(plat);

                DialogHelper.tampilkanAlert(
                        Alert.AlertType.INFORMATION,
                        "Detail Kendaraan",
                        "Nomor Plat: " + k.getNomorPlat()
                        + "\nMerk: " + k.getMerk()
                        + "\nJam Masuk: " + k.getJamMasuk()
                        + ":00\nJenis: "
                        + k.getClass().getSimpleName());

            } catch (KendaraanTidakDitemukanException e) {

                DialogHelper.tampilkanAlert(
                        Alert.AlertType.ERROR,
                        "Data Tidak Ditemukan",
                        e.getMessage());
            }
        }
    }

    // SIMPAN DATA
    @FXML
    private void handleSimpan(ActionEvent event) {

        if (DialogHelper.konfirmasi(
                "Simpan Data",
                "Apakah Anda ingin menyimpan seluruh data parkir?")) {

            SistemParkirFXApp.sistem.simpanDataKeFile();

            SistemParkirFXApp.sistem.catatLog(
                    "Data parkir disimpan melalui dashboard.");

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Data berhasil disimpan.");
        }
    }

    // BACA LOG
    @FXML
    private void handleLog(ActionEvent event) {

        SistemParkirFXApp.sistem.bacaLogTransaksi();

        DialogHelper.tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Log Aktivitas",
                "Riwayat aktivitas ditampilkan melalui terminal NetBeans.");
    }

    // TRANSAKSI KENDARAAN KELUAR
    @FXML
    private void handleTransaksi(ActionEvent event) {

        String terpilih = listKendaraan
                .getSelectionModel()
                .getSelectedItem();

        if (terpilih == null) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Pilih Kendaraan",
                    "Pilih kendaraan dari daftar terlebih dahulu.");

            return;
        }

        try {

            String plat = terpilih
                    .split("\\|")[0].trim();

            Kendaraan kendaraan =
                    SistemParkirFXApp.sistem
                            .cariKendaraan(plat);

            Optional<String> idPetugas =
                    DialogHelper.inputTeks(
                            "Petugas Parkir",
                            "Masukkan ID petugas:",
                            "P001");

            if (!idPetugas.isPresent()) {
                return;
            }

            Petugas petugas =
                    SistemParkirFXApp.sistem
                            .cariPetugas(
                                    idPetugas.get().trim());

            if (petugas == null) {

                DialogHelper.tampilkanAlert(
                        Alert.AlertType.ERROR,
                        "Petugas Tidak Ditemukan",
                        "ID petugas tidak terdaftar.");

                return;
            }

            Optional<String> jamKeluarInput =
                    DialogHelper.inputTeks(
                            "Jam Keluar",
                            "Masukkan jam keluar (0-23):",
                            "17");

            if (!jamKeluarInput.isPresent()) {
                return;
            }

            int jamKeluar = Integer.parseInt(
                    jamKeluarInput.get().trim());

            if (jamKeluar < 0 || jamKeluar > 23) {

                throw new IllegalArgumentException(
                        "Jam keluar harus antara 0 sampai 23.");
            }

            transaksiParkir(
                    petugas, kendaraan, jamKeluar);

        } catch (NumberFormatException e) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Input",
                    "Jam keluar harus berupa angka.");

        } catch (KendaraanTidakDitemukanException
                | IllegalArgumentException e) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Transaksi Gagal",
                    e.getMessage());

        } catch (Exception e) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Sistem",
                    e.getMessage());

            e.printStackTrace();
        }
    }

    // EKSEKUSI TRANSAKSI
    private void transaksiParkir(
            Petugas petugas,
            Kendaraan kendaraan,
            int jamKeluar) {

        transaksi.prosesTransaksi(
                petugas,
                kendaraan,
                jamKeluar,
                SistemParkirFXApp.sistem);

        SistemParkirFXApp.sistem
                .getDaftarParkir()
                .remove(kendaraan);

        SistemParkirFXApp.sistem.simpanDataKeFile();

        refreshDaftar();

        lblStatus.setText(
                "Transaksi kendaraan berhasil diproses.");

        DialogHelper.tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Transaksi Selesai",
                "Kendaraan berhasil keluar dari area parkir.\n"
                + "Silakan periksa bukti transaksi di Output NetBeans.");
    }

    // REFRESH
    @FXML
    private void handleRefresh(ActionEvent event) {

        refreshDaftar();

        lblStatus.setText(
                "Daftar kendaraan diperbarui.");
    }

    // LOGOUT
    @FXML
    private void handleLogout(ActionEvent event) {

        if (DialogHelper.konfirmasi(
                "Konfirmasi Logout",
                "Apakah Anda yakin ingin logout?")) {

            SistemParkirFXApp.sistem.simpanDataKeFile();

            SistemParkirFXApp.sistem.catatLog(
                    "Admin logout dari aplikasi.");

            SistemParkirFXApp.instance.kembaliKeLogin();
        }
    }
}