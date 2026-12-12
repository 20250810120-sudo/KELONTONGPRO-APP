package view;

import controller.PelangganController;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Pelanggan;
import util.UI;

class PelangganPanel extends Halaman {
    private final PelangganController controller = new PelangganController();
    private final DefaultTableModel model = UI.model("ID", "Nama", "No. HP", "Alamat");
    private final JTable tabel = UI.tabel(model);
    private final JTextField cari = new JTextField(20);
    private final JTextField nama = new JTextField();
    private final JTextField noHp = new JTextField();
    private final JTextField alamat = new JTextField();
    private List<Pelanggan> data = List.of();
    private int idTerpilih;

    PelangganPanel() {
        super("Data Pelanggan");
        cari.addActionListener(e -> tampilkan());
        JPanel baris = new JPanel();
        baris.add(new JLabel("Cari pelanggan"));
        baris.add(cari);
        baris.add(UI.tombol("Cari", this::tampilkan));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(baris, BorderLayout.WEST);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.add(atas, BorderLayout.NORTH);
        tengah.add(UI.gulung(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
        add(UI.form(new String[] {"Nama", "No. HP", "Alamat"}, new JComponent[] {nama, noHp, alamat},
                UI.tombolUtama("Tambah", () -> simpan(0)),
                UI.tombol("Ubah", this::ubah),
                UI.tombol("Hapus", this::hapus),
                UI.tombol("Bersihkan", this::muat)), BorderLayout.EAST);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (i >= 0) {
                Pelanggan p = data.get(i);
                idTerpilih = p.id();
                nama.setText(p.nama());
                noHp.setText(p.noHp());
                alamat.setText(p.alamat());
            }
        });
    }

    @Override
    void muat() {
        idTerpilih = 0;
        for (JTextField f : new JTextField[] {cari, nama, noHp, alamat}) {
            f.setText("");
        }
        tampilkan();
    }

    private void tampilkan() {
        UI.coba(this, () -> {
            data = controller.cari(cari.getText());
            model.setRowCount(0);
            for (Pelanggan p : data) {
                model.addRow(new Object[] {p.id(), p.nama(), p.noHp(), p.alamat()});
            }
        });
    }

    private void simpan(int id) {
        UI.coba(this, () -> {
            controller.simpan(id, nama.getText(), noHp.getText(), alamat.getText());
            UI.info(this, "Data pelanggan tersimpan.");
            muat();
        });
    }

    private void ubah() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih pelanggan di tabel terlebih dahulu.");
            return;
        }
        simpan(idTerpilih);
    }

    private void hapus() {
        if (idTerpilih == 0) {
            UI.info(this, "Pilih pelanggan di tabel terlebih dahulu.");
            return;
        }
        if (UI.tanya(this, "Hapus pelanggan " + nama.getText() + "?")) {
            UI.coba(this, () -> {
                controller.hapus(idTerpilih);
                muat();
            });
        }
    }
}
