package view;

import controller.KategoriController;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Kategori;
import util.UI;

class KategoriPanel extends Halaman {
    private final KategoriController controller = new KategoriController();
    private final DefaultTableModel model = UI.model("ID", "Nama Kategori");
    private final JTable tabel = UI.tabel(model);
    private final JTextField nama = new JTextField();
    private List<Kategori> data = List.of();
    private int idTerpilih;

    KategoriPanel() {
        super("Data Kategori");
        add(UI.gulung(tabel), BorderLayout.CENTER);
        add(UI.form(new String[] {"Nama Kategori"}, new JComponent[] {nama},
                UI.tombolUtama("Tambah", () -> simpan(0)),
                UI.tombol("Ubah", this::ubah),
                UI.tombol("Hapus", this::hapus),
                UI.tombol("Bersihkan", this::muat)), BorderLayout.EAST);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                idTerpilih = data.get(baris).id();
                nama.setText(data.get(baris).nama());
            }
        });
    }

    @Override
    void muat() {
        idTerpilih = 0;
        nama.setText("");
        UI.coba(this, () -> {
            data = controller.semua();
            model.setRowCount(0);
            for (Kategori k : data) {
                model.addRow(new Object[] {k.id(), k.nama()});
            }
        });
    }

    private void simpan(int id) {
        UI.coba(this, () -> {
            controller.simpan(id, nama.getText());
            UI.info(this, "Kategori tersimpan.");
            muat();
        });
    }

    private void ubah() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih kategori di tabel terlebih dahulu.");
            return;
        }
        simpan(idTerpilih);
    }

    private void hapus() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih kategori di tabel terlebih dahulu.");
            return;
        }
        if (UI.tanya(this, "Hapus kategori " + nama.getText() + "?")) {
            UI.coba(this, () -> {
                controller.hapus(idTerpilih);
                muat();
            });
        }
    }
}
