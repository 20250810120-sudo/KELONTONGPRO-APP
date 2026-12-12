package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Pengguna;
import util.PasswordUtil;
import util.Validasi;

public class AuthController {
    public Pengguna login(String username, String password) throws SQLException {
        String user = Validasi.wajib(username, "Username", 50);
        if (password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        String sql = "SELECT id_pengguna, nama, role FROM pengguna WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(rs.getInt(1), rs.getString(2), rs.getString(3));
                }
            }
        }
        throw new IllegalArgumentException("Username atau password salah.");
    }
}
