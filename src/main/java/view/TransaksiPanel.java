package view;

import controller.BarangController;
import controller.PelangganController;
import controller.PenjualanController;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.DefaultFormatter;
import model.Barang;
import model.DetailPenjualan;
import model.Pelanggan;
import util.Format;
import util.UI;

class TransaksiPanel extends Halaman {
    private final JComboBox<Pelanggan> pelanggan = new JComboBox<>();
    private final JComboBox<Barang> barang = new JComboBox<>();
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JComboBox<String> metode = new JComboBox<>(new String[] {"Tunai", "QRIS", "Transfer Bank"});
    private final JLabel infoBarang = new JLabel(" ");
    private final JLabel subtotal = new JLabel(" ");
    private final JLabel total = UI.judul(" ", 24);
    private final DefaultTableModel model = UI.model("Nama Barang", "Jumlah", "Harga", "Subtotal");
    private final JTable tabel = UI.tabel(model);
    private final List<DetailPenjualan> keranjang = new ArrayList<>();

    TransaksiPanel() {
        super("Transaksi Penjualan");
        ((DefaultFormatter) ((JSpinner.DefaultEditor) jumlah.getEditor()).getTextField().getFormatter())
                .setCommitsOnValidEdit(true);
        barang.addActionListener(e -> hitungSubtotal());
        jumlah.addChangeListener(e -> hitungSubtotal());

        add(UI.form(new String[] {"Pelanggan", "Barang", "Harga / Stok", "Jumlah", "Subtotal", "Pembayaran"},
                new JComponent[] {pelanggan, barang, infoBarang, jumlah, subtotal, metode},
                UI.tombol("Tambah ke Keranjang", this::tambah),
                UI.tombol("Hapus Item Terpilih", this::hapusItem),
                UI.tombol("Batalkan Transaksi", this::kosongkan),
                UI.tombolUtama("Simpan Transaksi", this::simpan)), BorderLayout.WEST);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(total, BorderLayout.EAST);
        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.add(UI.gulung(tabel), BorderLayout.CENTER);
        tengah.add(bawah, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
    }

    /** Memuat ulang pilihan; keranjang yang belum disimpan tetap ada. */
    @Override
    void muat() {
        UI.coba(this, () -> {
            Pelanggan terpilih = (Pelanggan) pelanggan.getSelectedItem();
            pelanggan.removeAllItems();
            for (Pelanggan p : new PelangganController().cari("")) {
                pelanggan.addItem(p);
                if (terpilih != null && terpilih.id() == p.id()) {
                    pelanggan.setSelectedItem(p);
                }
            }
            barang.removeAllItems();
            for (Barang b : new BarangController().cari("")) {
                barang.addItem(b);
            }
        });
        hitungSubtotal();
        tampilkan();
    }

    private void hitungSubtotal() {
        Barang b = (Barang) barang.getSelectedItem();
        if (b == null) {
            infoBarang.setText("-");
            subtotal.setText("-");
            return;
        }
        infoBarang.setText(Format.rupiah(b.harga()) + " / stok " + b.stok());
        subtotal.setText(Format.rupiah(b.harga() * (Integer) jumlah.getValue()));
    }

    private void tambah() {
        Barang b = (Barang) barang.getSelectedItem();
        if (b == null) {
            UI.info(this, "Pilih barang terlebih dahulu.");
            return;
        }
        int baru = (Integer) jumlah.getValue();
        int posisi = -1;
        for (int i = 0; i < keranjang.size(); i++) {
            if (keranjang.get(i).idBarang() == b.id()) {
                posisi = i;
                baru += keranjang.get(i).jumlah();
            }
        }
        if (baru > b.stok()) {
            UI.info(this, "Stok tidak cukup. Stok tersedia: " + b.stok());
            return;
        }
        DetailPenjualan item = new DetailPenjualan(b.id(), b.nama(), baru, b.harga());
        if (posisi < 0) {
            keranjang.add(item);
        } else {
            keranjang.set(posisi, item);
        }
        jumlah.setValue(1);
        tampilkan();
    }

    private void hapusItem() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UI.info(this, "Pilih item di keranjang terlebih dahulu.");
            return;
        }
        keranjang.remove(baris);
        tampilkan();
    }

    private void kosongkan() {
        keranjang.clear();
        jumlah.setValue(1);
        tampilkan();
    }

    private void tampilkan() {
        model.setRowCount(0);
        long jumlahTotal = 0;
        for (DetailPenjualan d : keranjang) {
            model.addRow(new Object[] {d.namaBarang(), d.jumlah(), Format.rupiah(d.harga()),
                    Format.rupiah(d.subtotal())});
            jumlahTotal += d.subtotal();
        }
        total.setText("Total: " + Format.rupiah(jumlahTotal));
    }

    private void simpan() {
        UI.coba(this, () -> {
            int id = new PenjualanController().simpan((Pelanggan) pelanggan.getSelectedItem(),
                    (String) metode.getSelectedItem(), keranjang);
            UI.info(this, "Transaksi #" + id + " berhasil disimpan.\n" + total.getText());
            kosongkan();
            muat();
        });
    }
}
