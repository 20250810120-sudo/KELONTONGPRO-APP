package view;

import controller.BarangController;
import controller.KategoriController;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.Kategori;
import util.Format;
import util.UI;

class BarangPanel extends Halaman {
    private final BarangController controller = new BarangController();
    private final DefaultTableModel model = UI.model("Kode", "Nama Barang", "Kategori", "Stok", "Harga");
    private final JTable tabel = UI.tabel(model);
    private final JTextField cari = new JTextField(20);
    private final JTextField kode = new JTextField();
    private final JTextField nama = new JTextField();
    private final JComboBox<Kategori> kategori = new JComboBox<>();
    private final JTextField stok = new JTextField();
    private final JTextField harga = new JTextField();
    private List<Barang> data = List.of();
    private int idTerpilih;

    BarangPanel() {
        super("Data Barang");
        JButton tombolCari = UI.tombol("Cari", this::tampilkan);
        cari.addActionListener(e -> tampilkan());
        JPanel baris = new JPanel();
        baris.add(new JLabel("Cari barang"));
        baris.add(cari);
        baris.add(tombolCari);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(baris, BorderLayout.WEST);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.add(atas, BorderLayout.NORTH);
        tengah.add(UI.gulung(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
        add(UI.form(new String[] {"Kode", "Nama", "Kategori", "Stok", "Harga (Rp)"},
                new JComponent[] {kode, nama, kategori, stok, harga},
                UI.tombolUtama("Tambah", () -> simpan(0)),
                UI.tombol("Ubah", this::ubah),
                UI.tombol("Hapus", this::hapus),
                UI.tombol("Bersihkan", this::bersihkan)), BorderLayout.EAST);

        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());
    }

    @Override
    void muat() {
        UI.coba(this, () -> {
            kategori.removeAllItems();
            for (Kategori k : new KategoriController().semua()) {
                kategori.addItem(k);
            }
        });
        bersihkan();
    }

    private void tampilkan() {
        UI.coba(this, () -> {
            data = controller.cari(cari.getText());
            model.setRowCount(0);
            for (Barang b : data) {
                model.addRow(new Object[] {b.kode(), b.nama(), b.namaKategori(), b.stok(),
                        Format.rupiah(b.harga())});
            }
        });
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Barang b = data.get(baris);
        idTerpilih = b.id();
        kode.setText(b.kode());
        nama.setText(b.nama());
        stok.setText(String.valueOf(b.stok()));
        harga.setText(String.valueOf(b.harga()));
        for (int i = 0; i < kategori.getItemCount(); i++) {
            if (kategori.getItemAt(i).id() == b.idKategori()) {
                kategori.setSelectedIndex(i);
            }
        }
    }

    private void simpan(int id) {
        UI.coba(this, () -> {
            controller.simpan(id, kode.getText(), nama.getText(), (Kategori) kategori.getSelectedItem(),
                    stok.getText(), harga.getText());
            UI.info(this, "Data barang tersimpan.");
            bersihkan();
        });
    }

    private void ubah() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih barang di tabel terlebih dahulu.");
            return;
        }
        simpan(idTerpilih);
    }

    private void hapus() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih barang di tabel terlebih dahulu.");
            return;
        }
        if (UI.tanya(this, "Hapus barang " + nama.getText() + "?")) {
            UI.coba(this, () -> {
                controller.hapus(idTerpilih);
                bersihkan();
            });
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        for (JTextField f : new JTextField[] {cari, kode, nama, stok, harga}) {
            f.setText("");
        }
        tabel.clearSelection();
        tampilkan();
    }
}
