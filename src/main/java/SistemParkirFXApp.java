import java.io.IOException;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class SistemParkirFXApp extends Application {
    public static SistemParkirFXApp instance;

    public static ManajemenParkir sistem;

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        instance = this;

        sistem = ManajemenParkir.muatDataDariFile();

        if (sistem == null) {
            sistem = new ManajemenParkir(
                    "Parkir Sistem Parkir", 50);

            sistem.tambahKendaraan(
                    new Mobil("BE1234AA", "Toyota", 8, 4));

            sistem.tambahKendaraan(
                    new Motor("BE2345BB", "Honda", 9, true));

            sistem.tambahKendaraan(
                    new Truk("BE3456CC", "Mitsubishi", 7, 6));

            sistem.tambahKendaraan(
                    new Mobil("BE4567DD", "Daihatsu", 10, 4));

            sistem.tambahKendaraan(
                    new Motor("BE5678EE", "Yamaha", 11, false));

            sistem.tambahPetugas(new Petugas("P001", "Andi"));
            sistem.tambahPetugas(new Petugas("P002", "Siti"));
            sistem.tambahPetugas(new Petugas("P003", "Budi"));
        }

        buatSceneLogin();

        stage.setTitle("Sistem Parkir");
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setResizable(false);
        stage.setScene(sceneLogin);

        stage.setOnCloseRequest((WindowEvent event) -> {
            boolean keluar = DialogHelper.konfirmasi(
                    "Konfirmasi Keluar",
                    "Simpan data dan keluar dari aplikasi?");

            if (keluar) {
                sistem.simpanDataKeFile();
                sistem.catatLog("Aplikasi ditutup.");
            } else {
                event.consume();
            }
        });

        stage.centerOnScreen();
        stage.show();
    }
    
    public void kembaliKeLogin() {
    stage.setTitle("Sistem Parkir - Login");
    stage.setResizable(false);
    stage.setScene(sceneLogin);
    stage.centerOnScreen();
}

    private void buatSceneLogin() {

        Label judul = new Label("SISTEM PARKIR");
        judul.setStyle(
                "-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #176B5B;");

        Label subjudul = new Label(
                "Silakan login untuk masuk ke dashboard");

        TextField username = new TextField();
        username.setPromptText("Masukkan username");

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(15);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Username"), 0, 0);
        form.add(username, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(password, 1, 1);

        Button btnLogin = new Button("LOGIN");
        btnLogin.setDefaultButton(true);
        btnLogin.setStyle(
                "-fx-background-color: #176B5B;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-pref-width: 220px;");

        btnLogin.setOnAction((ActionEvent event) -> {

            Object sumber = event.getSource();

            if (sumber != btnLogin) {
                return;
            }

            String user = username.getText().trim();
            String pass = password.getText();

            if (user.isEmpty() || pass.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(
                        Alert.AlertType.WARNING,
                        "Login Gagal",
                        "Username dan password wajib diisi.");
                return;
            }

            if (user.equals("admin") && pass.equals("12345")) {
                tampilkanDashboard();

                sistem.catatLog("Petugas admin berhasil login.");

                DialogHelper.tampilkanAlert(
                        Alert.AlertType.INFORMATION,
                        "Login Berhasil",
                        "Selamat datang di Sistem Parkir.");
            } else {
                DialogHelper.tampilkanAlert(
                        Alert.AlertType.ERROR,
                        "Login Gagal",
                        "Username atau password salah.");
            }
        });

        password.setOnAction(event -> btnLogin.fire());

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(
                judul, subjudul, form, btnLogin);

        root.setStyle("-fx-background-color: #F1F7F4;");

        sceneLogin = new Scene(root, 900, 650);
    }

    public void tampilkanDashboard() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/DashboardView.fxml"));

            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setStage(stage);

            sceneDashboard = new Scene(root, 1100, 750);

            stage.setTitle("Sistem Parkir - Dashboard");
            stage.setResizable(true);
            stage.setMinWidth(900);
            stage.setMinHeight(650);
            stage.setScene(sceneDashboard);
            stage.centerOnScreen();

        } catch (IOException | NullPointerException e) {

            DialogHelper.tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Tampilan",
                    "Dashboard gagal dimuat: " + e.getMessage());

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
