package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Pengguna;
import util.UI;

public class MainFrame extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, JButton> menu = new LinkedHashMap<>();

    public MainFrame(Pengguna pengguna) {
        super("KELONTONGPRO");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel daftarMenu = new JPanel(new GridLayout(0, 1, 0, 6));
        daftarMenu.setBackground(UI.ABU);
        JLabel nama = UI.judul("KELONTONGPRO", 18);
        daftarMenu.add(nama);
        daftarMenu.add(new JLabel(pengguna.nama() + " (" + pengguna.role() + ")"));

        tambahHalaman(daftarMenu, "Dashboard", new DashboardPanel());
        tambahHalaman(daftarMenu, "Data Barang", new BarangPanel());
        tambahHalaman(daftarMenu, "Data Kategori", new KategoriPanel());
        tambahHalaman(daftarMenu, "Data Pelanggan", new PelangganPanel());
        tambahHalaman(daftarMenu, "Transaksi Penjualan", new TransaksiPanel());
        tambahHalaman(daftarMenu, "Riwayat Transaksi", new RiwayatPanel());
        tambahHalaman(daftarMenu, "Laporan", new LaporanPanel());

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(UI.ABU);
        samping.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        samping.add(daftarMenu, BorderLayout.NORTH);
        samping.add(UI.tombol("Logout", this::logout), BorderLayout.SOUTH);

        add(samping, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);

        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(layar.width * 9 / 10, layar.height * 9 / 10);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        buka("Dashboard");
    }

    private void tambahHalaman(JPanel daftarMenu, String judul, Halaman halaman) {
        JButton b = UI.tombol(judul, () -> buka(judul));
        b.putClientProperty("halaman", halaman);
        menu.put(judul, b);
        daftarMenu.add(b);
        isi.add(halaman, judul);
    }

    private void buka(String judul) {
        menu.forEach((nama, b) -> {
            boolean aktif = nama.equals(judul);
            b.setBackground(aktif ? UI.HITAM : UI.PUTIH);
            b.setForeground(aktif ? UI.PUTIH : UI.HITAM);
        });
        kartu.show(isi, judul);
        ((Halaman) menu.get(judul).getClientProperty("halaman")).muat();
    }

    private void logout() {
        if (UI.tanya(this, "Keluar dari akun ini?")) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
