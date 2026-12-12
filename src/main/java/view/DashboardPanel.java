package view;

import controller.DashboardController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import util.Format;
import util.UI;

class DashboardPanel extends Halaman {
    private final JLabel[] nilai = new JLabel[4];

    DashboardPanel() {
        super("Dashboard KELONTONGPRO");
        String[] judul = {"Jumlah Barang", "Jumlah Pelanggan", "Jumlah Transaksi", "Total Pendapatan"};
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        for (int i = 0; i < judul.length; i++) {
            nilai[i] = UI.judul("-", 30);
            JPanel kotak = new JPanel(new BorderLayout(0, 8));
            kotak.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UI.GARIS), BorderFactory.createEmptyBorder(20, 20, 20, 20)));
            kotak.add(new JLabel(judul[i]), BorderLayout.NORTH);
            kotak.add(nilai[i], BorderLayout.CENTER);
            grid.add(kotak);
        }
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(grid, BorderLayout.NORTH);
        add(atas, BorderLayout.CENTER);
    }

    @Override
    void muat() {
        UI.coba(this, () -> {
            long[] r = new DashboardController().ringkasan();
            for (int i = 0; i < 3; i++) {
                nilai[i].setText(String.valueOf(r[i]));
            }
            nilai[3].setText(Format.rupiah(r[3]));
        });
    }
}
