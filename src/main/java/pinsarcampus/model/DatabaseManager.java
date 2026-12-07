package pinsarcampus.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class DatabaseManager {
    // Nama file database di root direktori proyek
    private static final String FILE_NAME = "inventaris_pinsarcampus.csv";

    /**
     * Memeriksa apakah file database CSV sudah tersedia.
     * Jika belum ada, sistem akan membuatnya beserta header kolom.
     */
    public static void cekDanBuatDatabase() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                // Menulis header kolom pertama kali file dibuat
                writer.println("ID,Nama Barang,Jenis,Status,Tanggal Pinjam,Tanggal Kembali");
                System.out.println("Database CSV baru berhasil digenerate secara otomatis!");
            } catch (IOException e) {
                System.err.println("Gagal membuat file database: " + e.getMessage());
            }
        }
    }

    /**
     * Menyimpan seluruh daftar data dari tabel ke dalam file CSV secara permanen (termasuk tanggal)
     */
    public static void simpanSemuaData(javafx.collections.ObservableList<pinsarcampus.view.MainApp.InventarisModelView> listData) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            // Tulis header kolom
            pw.println("ID,Nama Barang,Jenis,Status,Tanggal Pinjam,Tanggal Kembali");
            // Tulis data baris per baris beserta tanggal pinjam & kembali yang diinput user
            for (pinsarcampus.view.MainApp.InventarisModelView item : listData) {
                pw.println(item.getId() + "," + item.getNama() + "," + item.getJenis() + "," + item.getStatus() + "," + item.getTanggalPinjam() + "," + item.getTanggalKembali());
            }
            System.out.println("Data berhasil disinkronkan ke database CSV!");
        } catch (IOException e) {
            System.err.println("Gagal menyimpan ke database CSV (Pastikan file tidak sedang dibuka di WPS/Excel!): " + e.getMessage());
        }
    }
}