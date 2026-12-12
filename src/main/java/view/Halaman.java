package view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import util.UI;

/** Dasar semua halaman: judul di atas, data dimuat ulang saat halaman dibuka. */
abstract class Halaman extends JPanel {
    Halaman(String judul) {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        add(UI.judul(judul, 22), BorderLayout.NORTH);
    }

    abstract void muat();
}
