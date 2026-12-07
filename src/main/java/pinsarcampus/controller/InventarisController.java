package pinsarcampus.controller;

import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import pinsarcampus.model.DatabaseManager;
import pinsarcampus.view.MainApp.InventarisModelView;

public class InventarisController {

    private final ObservableList<InventarisModelView> dataInventaris;
    private InventarisModelView selectedInventaris = null;

    public InventarisController(ObservableList<InventarisModelView> dataInventaris) {
        this.dataInventaris = dataInventaris;
    }

    public void setSelectInventaris(InventarisModelView item) {
        this.selectedInventaris = item;
    }

    public InventarisModelView getSelectedInventaris() {
        return selectedInventaris;
    }

    // Logika Simpan / Tambah / Update Data
    public void handleSimpan(TextField tfNama, TextField tfPinjam, TextField tfKembali, 
                             ComboBox<String> cbJenis, ComboBox<String> cbStatus, TableView<InventarisModelView> table) {
        try {
            String nama = tfNama.getText().trim();
            String jenis = cbJenis.getValue();
            String status = cbStatus.getValue();
            String pinjam = tfPinjam.getText().trim();
            String kembali = tfKembali.getText().trim();

            if (nama.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Peringatan", "Nama barang tidak boleh kosong!");
                return;
            }

            if (selectedInventaris == null) {
                // Tambah data baru
                String idBaru = "INV0" + (dataInventaris.size() + 1);
                dataInventaris.add(new InventarisModelView(idBaru, nama, jenis, status, pinjam, kembali));
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data inventaris baru berhasil ditambahkan dan disimpan ke database CSV!");
            } else {
                // Update data yang dipilih (Edit)
                selectedInventaris.setNama(nama);
                selectedInventaris.setJenis(jenis);
                selectedInventaris.setStatus(status);
                selectedInventaris.setTanggalPinjam(pinjam);
                selectedInventaris.setTanggalKembali(kembali);
                table.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data inventaris berhasil diperbarui dan disimpan ke database CSV!");
            }

            // Simpan perubahan secara permanen ke CSV
            DatabaseManager.simpanSemuaData(dataInventaris);
            clearForm(tfNama, tfPinjam, tfKembali, cbJenis, cbStatus);

        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Error", "Terjadi kesalahan: " + ex.getMessage());
        }
    }

    // Logika Hapus Data
    public void handleHapus(TableView<InventarisModelView> table, TextField tfNama, TextField tfPinjam, TextField tfKembali, ComboBox<String> cbJenis, ComboBox<String> cbStatus) {
        InventarisModelView selectedItem = table.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            dataInventaris.remove(selectedItem);
            DatabaseManager.simpanSemuaData(dataInventaris);
            clearForm(tfNama, tfPinjam, tfKembali, cbJenis, cbStatus);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil dihapus dari database!");
        } else {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris pada tabel yang ingin dihapus!");
        }
    }

    // Reset Form
    public void clearForm(TextField tfNama, TextField tfPinjam, TextField tfKembali, ComboBox<String> cbJenis, ComboBox<String> cbStatus) {
        tfNama.clear();
        tfPinjam.setText("-");
        tfKembali.setText("-");
        cbJenis.setValue("Elektronik");
        cbStatus.setValue("Tersedia");
        selectedInventaris = null;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}