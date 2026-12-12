package view;

import controller.AuthController;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.Pengguna;
import util.UI;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();

    public LoginFrame() {
        super("Login - KELONTONGPRO");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton masuk = UI.tombolUtama("Login", this::login);
        JButton keluar = UI.tombol("Keluar", () -> System.exit(0));

        JPanel judul = new JPanel(new BorderLayout(0, 4));
        judul.add(UI.judul("KELONTONGPRO", 26), BorderLayout.NORTH);
        judul.add(new JLabel("Sistem Informasi Penjualan dan Stok Sembako"), BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 20));
        isi.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));
        isi.add(judul, BorderLayout.NORTH);
        isi.add(UI.form(new String[] {"Username", "Password"}, new JComponent[] {username, password},
                masuk, keluar), BorderLayout.CENTER);
        setContentPane(isi);
        getRootPane().setDefaultButton(masuk);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        UI.coba(this, () -> {
            Pengguna p = new AuthController().login(username.getText(), new String(password.getPassword()));
            new MainFrame(p).setVisible(true);
            dispose();
        });
    }
}
