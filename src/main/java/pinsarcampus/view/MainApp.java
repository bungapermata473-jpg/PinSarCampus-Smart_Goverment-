package pinsarcampus.view;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pinsarcampus.controller.InventarisController;
import pinsarcampus.model.DatabaseManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class MainApp extends Application {

    private ObservableList<InventarisModelView> dataInventaris = FXCollections.observableArrayList();
    private static final String FILE_NAME = "inventaris_pinsarcampus.csv";
    
    // Inisialisasi Controller
    private InventarisController controller;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("PinSarCampus - Sistem Peminjaman Sarana Kampus");

        // Hubungkan data list ke Controller
        controller = new InventarisController(dataInventaris);

        // 1. Pastikan file CSV tersedia
        DatabaseManager.cekDanBuatDatabase();

        // 2. Muat data dari file CSV
        muatDataDariCSV();

        // Data default jika file kosong
        if (dataInventaris.isEmpty()) {
            dataInventaris.add(new InventarisModelView("INV001", "Proyektor Epson", "Elektronik", "Tersedia", "2026-06-01", "2026-06-03"));
            dataInventaris.add(new InventarisModelView("INV002", "Meja Rapat", "Furniture", "Tersedia", "-", "-"));
            DatabaseManager.simpanSemuaData(dataInventaris);
        }

        // --- KOMPONEN TABEL ---
        TableView<InventarisModelView> table = new TableView<>();
        table.setItems(dataInventaris);
        table.setPrefHeight(250);

        TableColumn<InventarisModelView, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        TableColumn<InventarisModelView, String> colNama = new TableColumn<>("Nama Barang");
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colNama.setPrefWidth(180);

        TableColumn<InventarisModelView, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenis"));
        colJenis.setPrefWidth(110);

        TableColumn<InventarisModelView, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        TableColumn<InventarisModelView, String> colPinjam = new TableColumn<>("Tanggal Pinjam");
        colPinjam.setCellValueFactory(new PropertyValueFactory<>("tanggalPinjam"));
        colPinjam.setPrefWidth(120);

        TableColumn<InventarisModelView, String> colKembali = new TableColumn<>("Tanggal Kembali");
        colKembali.setCellValueFactory(new PropertyValueFactory<>("tanggalKembali"));
        colKembali.setPrefWidth(120);

        table.getColumns().addAll(colId, colNama, colJenis, colStatus, colPinjam, colKembali);

        // --- FORM INPUT & EDIT ---
        GridPane formGrid = new GridPane();
        formGrid.setPadding(new Insets(10));
        formGrid.setVgap(10);
        formGrid.setHgap(15);
        formGrid.setStyle("-fx-background-color: #ffeef2; -fx-border-color: #f3a6b2; -fx-border-radius: 5;");

        Label lblHeaderForm = new Label("Form Input Inventaris (Klik baris tabel di atas untuk Edit/Isi Tanggal)");
        lblHeaderForm.setStyle("-fx-font-weight: bold; -fx-text-fill: #8b0000;");

        Label lblNama = new Label("Nama Barang:");
        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Speaker Aktif");

        Label lblJenis = new Label("Jenis Sarana:");
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Elektronik", "Furniture", "Ruangan");
        cbJenis.setValue("Elektronik");

        Label lblPinjam = new Label("Tgl Pinjam (YYYY-MM-DD):");
        TextField tfPinjam = new TextField("-");

        Label lblKembali = new Label("Tgl Kembali (YYYY-MM-DD):");
        TextField tfKembali = new TextField("-");

        Label lblStatus = new Label("Status Peminjaman:");
        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("Tersedia", "Dipinjam");
        cbStatus.setValue("Tersedia");

        Button btnSimpan = new Button("Tambah / Update Data");
        btnSimpan.setStyle("-fx-background-color: #8b0000; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnHapus = new Button("Hapus");
        btnHapus.setStyle("-fx-background-color: #555555; -fx-text-fill: white;");

        Button btnClear = new Button("Reset Form");

        formGrid.add(lblHeaderForm, 0, 0, 4, 1);
        formGrid.add(lblNama, 0, 1);
        formGrid.add(tfNama, 1, 1);
        formGrid.add(lblJenis, 2, 1);
        formGrid.add(cbJenis, 3, 1);

        formGrid.add(lblPinjam, 0, 2);
        formGrid.add(tfPinjam, 1, 2);
        formGrid.add(lblKembali, 2, 2);
        formGrid.add(tfKembali, 3, 2);

        formGrid.add(lblStatus, 0, 3);
        formGrid.add(cbStatus, 1, 3);
        
        HBox buttonBox = new HBox(10, btnSimpan, btnHapus, btnClear);
        formGrid.add(buttonBox, 1, 4, 3, 1);

        // --- EVENT: KLIK TABEL UNTUK EDIT ---
        table.setRowFactory(tv -> {
            TableRow<InventarisModelView> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    InventarisModelView selected = row.getItem();
                    controller.setSelectInventaris(selected);
                    tfNama.setText(selected.getNama());
                    cbJenis.setValue(selected.getJenis());
                    cbStatus.setValue(selected.getStatus());
                    tfPinjam.setText(selected.getTanggalPinjam());
                    tfKembali.setText(selected.getTanggalKembali());
                }
            });
            return row;
        });

        // --- EVENT: TOMBOL DILEMPAR KE CONTROLLER ---
        btnSimpan.setOnAction(e -> controller.handleSimpan(tfNama, tfPinjam, tfKembali, cbJenis, cbStatus, table));
        
        btnHapus.setOnAction(e -> controller.handleHapus(table, tfNama, tfPinjam, tfKembali, cbJenis, cbStatus));
        
        btnClear.setOnAction(e -> controller.clearForm(tfNama, tfPinjam, tfKembali, cbJenis, cbStatus));

        // --- LAYOUT UTAMA ---
        VBox root = new VBox(12);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #fff5f7;");

        Label titleLabel = new Label("SISTEM PEMINJAMAN SARANA KAMPUS (PINSARCAMPUS)");
        titleLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #8b0000;");

        root.getChildren().addAll(titleLabel, table, formGrid);

        Scene scene = new Scene(root, 760, 560);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void muatDataDariCSV() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        dataInventaris.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    dataInventaris.add(new InventarisModelView(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]));
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca database CSV: " + e.getMessage());
        }
    }

    // Kelas Model View
    public static class InventarisModelView {
        private final String id;
        private String nama;
        private String jenis;
        private String status;
        private String tanggalPinjam;
        private String tanggalKembali;

        public InventarisModelView(String id, String nama, String jenis, String status, String tanggalPinjam, String tanggalKembali) {
            this.id = id;
            this.nama = nama;
            this.jenis = jenis;
            this.status = status;
            this.tanggalPinjam = tanggalPinjam;
            this.tanggalKembali = tanggalKembali;
        }

        public String getId() { return id; }
        public String getNama() { return nama; }
        public String getJenis() { return jenis; }
        public String getStatus() { return status; }
        public String getTanggalPinjam() { return tanggalPinjam; }
        public String getTanggalKembali() { return tanggalKembali; }

        public void setNama(String nama) { this.nama = nama; }
        public void setJenis(String jenis) { this.jenis = jenis; }
        public void setStatus(String status) { this.status = status; }
        public void setTanggalPinjam(String tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }
        public void setTanggalKembali(String tanggalKembali) { this.tanggalKembali = tanggalKembali; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}