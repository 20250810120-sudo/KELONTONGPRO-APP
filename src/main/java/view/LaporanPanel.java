package view;

import controller.BarangController;
import controller.PenjualanController;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.Penjualan;
import util.Format;
import util.UI;

class LaporanPanel extends Halaman {
    private static final int BATAS_STOK_RENDAH = 10;

    private final JTextField dari = new JTextField(10);
    private final JTextField sampai = new JTextField(10);
    private final JLabel ringkasan = UI.judul(" ", 16);
    private final DefaultTableModel penjualan = UI.model("No", "Tanggal", "Pelanggan", "Total", "Pembayaran");
    private final DefaultTableModel stok = UI.model("Kode", "Nama Barang", "Kategori", "Stok", "Harga");
    private final DefaultTableModel stokRendah = UI.model("Kode", "Nama Barang", "Kategori", "Stok", "Harga");

    LaporanPanel() {
        super("Laporan");
        JPanel filter = new JPanel();
        filter.add(new JLabel("Dari (tahun-bulan-hari)"));
        filter.add(dari);
        filter.add(new JLabel("Sampai"));
        filter.add(sampai);
        filter.add(UI.tombolUtama("Tampilkan", this::tampilkanPenjualan));

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.add(filter, BorderLayout.WEST);
        atas.add(ringkasan, BorderLayout.SOUTH);
        JPanel tabPenjualan = new JPanel(new BorderLayout(0, 8));
        tabPenjualan.add(atas, BorderLayout.NORTH);
        tabPenjualan.add(UI.gulung(UI.tabel(penjualan)), BorderLayout.CENTER);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Penjualan", tabPenjualan);
        tab.addTab("Stok Barang", UI.gulung(UI.tabel(stok)));
        tab.addTab("Stok Rendah (maks. " + BATAS_STOK_RENDAH + ")", UI.gulung(UI.tabel(stokRendah)));
        add(tab, BorderLayout.CENTER);

        dari.setText(LocalDate.now().withDayOfMonth(1).toString());
        sampai.setText(LocalDate.now().toString());
    }

    @Override
    void muat() {
        tampilkanPenjualan();
        UI.coba(this, () -> {
            stok.setRowCount(0);
            stokRendah.setRowCount(0);
            for (Barang b : new BarangController().cari("")) {
                Object[] baris = {b.kode(), b.nama(), b.namaKategori(), b.stok(), Format.rupiah(b.harga())};
                stok.addRow(baris);
                if (b.stok() <= BATAS_STOK_RENDAH) {
                    stokRendah.addRow(baris);
                }
            }
        });
    }

    private void tampilkanPenjualan() {
        UI.coba(this, () -> {
            LocalDate awal;
            LocalDate akhir;
            try {
                awal = LocalDate.parse(dari.getText().trim());
                akhir = LocalDate.parse(sampai.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format tanggal: tahun-bulan-hari, contoh 2026-12-31.");
            }
            if (awal.isAfter(akhir)) {
                throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
            }
            List<Penjualan> data = new PenjualanController().daftar(awal, akhir);
            penjualan.setRowCount(0);
            long pendapatan = 0;
            for (Penjualan p : data) {
                penjualan.addRow(new Object[] {p.id(), Format.waktu(p.tanggal()), p.namaPelanggan(),
                        Format.rupiah(p.total()), p.metode()});
                pendapatan += p.total();
            }
            ringkasan.setText("Jumlah transaksi: " + data.size() + "     Total pendapatan: "
                    + Format.rupiah(pendapatan));
        });
    }
}
