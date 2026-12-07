import java.util.Optional;
import java.util.List;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    public static void tampilkanAlert(
            Alert.AlertType tipe,
            String judul,
            String pesan) {

        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static boolean konfirmasi(
            String judul,
            String pesan) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        Optional<ButtonType> hasil = alert.showAndWait();

        return hasil.isPresent()
                && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(
            String judul,
            String pesan,
            String nilaiAwal) {

        TextInputDialog dialog =
                new TextInputDialog(nilaiAwal);

        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.setContentText(pesan);

        return dialog.showAndWait();
    }

    public static <T> Optional<T> pilihData(
            String judul,
            String pesan,
            List<T> pilihan) {

        ChoiceDialog<T> dialog = new ChoiceDialog<>(
                pilihan.isEmpty() ? null : pilihan.get(0),
                pilihan
        );

        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.setContentText(pesan);

        return dialog.showAndWait();
    }
}