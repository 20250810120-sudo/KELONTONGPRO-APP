package view;

import controller.PenjualanController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.DetailPenjualan;
import model.Penjualan;
import util.Format;
import util.UI;

class RiwayatPanel extends Halaman {
    private final PenjualanController controller = new PenjualanController();
    private final DefaultTableModel model = UI.model("No", "Tanggal", "Pelanggan", "Total", "Pembayaran");
    private final JTable tabel = UI.tabel(model);
    private final DefaultTableModel modelDetail = UI.model("Nama Barang", "Jumlah", "Harga", "Subtotal");
    private List<Penjualan> data = List.of();

    RiwayatPanel() {
        super("Riwayat Transaksi");
        JPanel detail = new JPanel(new BorderLayout(0, 8));
        detail.add(new JLabel("Detail barang (klik transaksi di atas)"), BorderLayout.NORTH);
        detail.add(UI.gulung(UI.tabel(modelDetail)), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 16));
        tengah.add(UI.gulung(tabel));
        tengah.add(detail);
        add(tengah, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
    }

    @Override
    void muat() {
        UI.coba(this, () -> {
            data = controller.daftar(LocalDate.of(2000, 1, 1), LocalDate.now().plusYears(1));
            model.setRowCount(0);
            modelDetail.setRowCount(0);
            for (Penjualan p : data) {
                model.addRow(new Object[] {p.id(), Format.waktu(p.tanggal()), p.namaPelanggan(),
                        Format.rupiah(p.total()), p.metode()});
            }
        });
    }

    private void tampilkanDetail() {
        int baris = tabel.getSelectedRow();
        modelDetail.setRowCount(0);
        if (baris < 0) {
            return;
        }
        UI.coba(this, () -> {
            for (DetailPenjualan d : controller.detail(data.get(baris).id())) {
                modelDetail.addRow(new Object[] {d.namaBarang(), d.jumlah(), Format.rupiah(d.harga()),
                        Format.rupiah(d.subtotal())});
            }
        });
    }
}
