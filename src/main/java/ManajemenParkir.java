import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.FileWriter;
import java.io.File;
import java.util.Scanner;
import java.time.LocalDateTime;

public class ManajemenParkir implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String FILE_DATA = "data_parkir.dat";

    private final FasilitasParkir fasilitas;
    private final ArrayList<Kendaraan> daftarParkir;
    private final HashMap<String, Petugas> dataPetugas;

    public ManajemenParkir(String namaArea, int kapasitas) {
        fasilitas = new FasilitasParkir(namaArea, kapasitas);
        daftarParkir = new ArrayList<>();
        dataPetugas = new HashMap<>();
    }

    public void tampilkanInfoFasilitas() {
        fasilitas.tampilkanInfo();
    }

    public void tambahKendaraan(Kendaraan kendaraan) {
        if (kendaraan == null) {
            throw new IllegalArgumentException("Objek kendaraan tidak boleh null.");
        }

        daftarParkir.add(kendaraan);
    }

    public ArrayList<Kendaraan> getDaftarParkir() {
        return daftarParkir;
    }

    public Kendaraan cariKendaraan(String plat)
            throws KendaraanTidakDitemukanException {

        if (plat == null || plat.trim().isEmpty()) {
            throw new KendaraanTidakDitemukanException(
                    "Nomor plat tidak boleh kosong.");
        }

        for (Kendaraan kendaraan : daftarParkir) {
            if (kendaraan.getNomorPlat().equalsIgnoreCase(plat.trim())) {
                return kendaraan;
            }
        }

        throw new KendaraanTidakDitemukanException(
                "Kendaraan dengan plat " + plat + " tidak ditemukan.");
    }

    public void tampilkanSemuaKendaraan() {
        if (daftarParkir.isEmpty()) {
            System.out.println("Belum ada kendaraan terparkir.");
            return;
        }

        for (int i = 0; i < daftarParkir.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarParkir.get(i).tampilkanInfo();
        }

        System.out.println("Jumlah kendaraan: " + daftarParkir.size());
    }

    public void tambahPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Objek petugas tidak boleh null.");
        }

        dataPetugas.put(petugas.getId().toUpperCase(), petugas);
    }

    public Petugas cariPetugas(String id) {
        if (id == null || !dataPetugas.containsKey(id.trim().toUpperCase())) {
            return null;
        }

        return dataPetugas.get(id.trim().toUpperCase());
    }

    public void tampilkanSemuaPetugas() {
        System.out.println("Jumlah petugas: " + dataPetugas.size());

        for (String id : dataPetugas.keySet()) {
            dataPetugas.get(id).tampilkanInfo();
        }
    }

    public int getJumlahKendaraan() {
        return daftarParkir.size();
    }

    // SERIALIZATION
    public void simpanDataKeFile() {
        ObjectOutputStream output = null;

        try {
            output = new ObjectOutputStream(
                    new FileOutputStream(FILE_DATA));

            output.writeObject(this);

            System.out.println("Serialization berhasil. Data tersimpan ke "
                    + FILE_DATA);

        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());

        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (IOException e) {
                    System.out.println("Gagal menutup file data: "
                            + e.getMessage());
                }
            }
        }
    }

    // DESERIALIZATION
    public static ManajemenParkir muatDataDariFile() {
        ObjectInputStream input = null;

        try {
            input = new ObjectInputStream(
                    new FileInputStream(FILE_DATA));

            ManajemenParkir data =
                    (ManajemenParkir) input.readObject();

            System.out.println("Deserialization berhasil. Data dimuat dari "
                    + FILE_DATA);

            return data;

        } catch (FileNotFoundException e) {
            System.out.println("File data belum ada. Program menggunakan data awal.");

        } catch (IOException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());

        } catch (ClassNotFoundException e) {
            System.out.println("Class data tidak ditemukan: " + e.getMessage());

        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    System.out.println("Gagal menutup file data: "
                            + e.getMessage());
                }
            }
        }

        return null;
    }

    // MENULIS LOG KE FILE TXT
    public void catatLog(String aktivitas) {
        FileWriter writer = null;

        try {
            writer = new FileWriter("log_parkir.txt", true);

            writer.write(LocalDateTime.now()
                    + " - " + aktivitas
                    + System.lineSeparator());

            writer.close();
            writer = null;

        } catch (IOException e) {
            System.out.println("Gagal menulis log: " + e.getMessage());

        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("Gagal menutup file log: "
                            + e.getMessage());
                }
            }
        }
    }

    // MEMBACA LOG DARI FILE TXT
    public void bacaLogTransaksi() {
        File file = new File("log_parkir.txt");
        Scanner pembaca = null;

        try {
            pembaca = new Scanner(file);

            System.out.println("\n===== RIWAYAT AKTIVITAS PARKIR =====");

            while (pembaca.hasNextLine()) {
                System.out.println(pembaca.nextLine());
            }

        } catch (FileNotFoundException e) {
            System.out.println("File log_parkir.txt belum ditemukan.");

        } finally {
            if (pembaca != null) {
                pembaca.close();
            }

            System.out.println("Pembacaan file log selesai.");
        }
    }
}