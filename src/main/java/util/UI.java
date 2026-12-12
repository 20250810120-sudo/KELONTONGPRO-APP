package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

/** Tema hitam putih dan komponen yang dipakai berulang. */
public final class UI {
    public static final Color PUTIH = Color.WHITE;
    public static final Color ABU = new Color(244, 244, 245);
    public static final Color GARIS = new Color(212, 212, 216);
    public static final Color HITAM = new Color(24, 24, 27);

    private UI() {
    }

    public static void pasangTema() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tema bawaan dipakai: " + e.getMessage());
        }
        FontUIResource font = new FontUIResource("SansSerif", Font.PLAIN, 13);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, font);
            }
        }
        for (String key : new String[] {"Panel.background", "OptionPane.background", "Viewport.background"}) {
            UIManager.put(key, new ColorUIResource(PUTIH));
        }
        UIManager.put("Label.foreground", new ColorUIResource(HITAM));
        UIManager.put("ComboBox.background", new ColorUIResource(PUTIH));
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
    }

    public static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setUI(new BasicButtonUI());
        b.setBackground(ABU);
        b.setForeground(HITAM);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    public static JButton tombolUtama(String teks, Runnable aksi) {
        JButton b = tombol(teks, aksi);
        b.setBackground(HITAM);
        b.setForeground(PUTIH);
        return b;
    }

    public static JLabel judul(String teks, int ukuran) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, ukuran));
        return l;
    }

    public static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kol) {
                return false;
            }
        };
    }

    public static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(GARIS);
        t.setSelectionForeground(HITAM);
        t.setGridColor(ABU);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setBackground(ABU);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static JScrollPane gulung(JTable tabel) {
        JScrollPane s = new JScrollPane(tabel);
        s.setBorder(BorderFactory.createLineBorder(GARIS));
        s.setPreferredSize(new Dimension(400, 200));
        return s;
    }

    /** Form dua kolom: label di kiri, input di kanan, tombol di bawah. */
    public static JPanel form(String[] label, JComponent[] input, JButton... tombol) {
        JPanel isi = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < label.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            isi.add(new JLabel(label[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            input[i].setPreferredSize(new Dimension(200, 30));
            isi.add(input[i], c);
        }
        c.gridx = 0;
        c.gridwidth = 2;
        for (int i = 0; i < tombol.length; i++) {
            c.gridy = label.length + i;
            isi.add(tombol[i], c);
        }
        JPanel luar = new JPanel(new BorderLayout());
        luar.add(isi, BorderLayout.NORTH);
        return luar;
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean tanya(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Menjalankan aksi dan menampilkan pesan yang mudah dipahami bila gagal. */
    public static void coba(Component induk, Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (IllegalArgumentException | IllegalStateException e) {
            galat(induk, e.getMessage());
        } catch (SQLException e) {
            String kode = e.getSQLState() == null ? "" : e.getSQLState();
            if (kode.startsWith("23")) {
                galat(induk, "Data ditolak: kode/nama sudah dipakai, atau data masih digunakan di tabel lain.");
            } else if (kode.startsWith("08")) {
                galat(induk, "Tidak bisa terhubung ke MySQL.\nPastikan MySQL di XAMPP sudah Start.");
            } else {
                galat(induk, "Kesalahan database: " + e.getMessage());
            }
        }
    }

    private static void galat(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    public interface Aksi {
        void jalankan() throws SQLException;
    }
}
