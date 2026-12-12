package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pelanggan;
import util.Validasi;

public class PelangganController {
    public List<Pelanggan> cari(String kata) throws SQLException {
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_hp, alamat FROM pelanggan "
                + "WHERE nama_pelanggan LIKE ? OR no_hp LIKE ? OR alamat LIKE ? ORDER BY id_pelanggan";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, "%" + kata.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
                }
            }
        }
        return hasil;
    }

    /** id = 0 berarti pelanggan baru. */
    public void simpan(int id, String nama, String noHp, String alamat) throws SQLException {
        String namaBersih = Validasi.wajib(nama, "Nama pelanggan", 100);
        String hp = Validasi.wajib(noHp, "No. HP", 20);
        if (!hp.equals("-") && !hp.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("No. HP harus 8-15 digit angka, atau isi - jika tidak ada.");
        }
        String alamatBersih = Validasi.wajib(alamat, "Alamat", 255);
        String sql = id == 0
                ? "INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat) VALUES (?, ?, ?)"
                : "UPDATE pelanggan SET nama_pelanggan = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, namaBersih);
            ps.setString(2, hp);
            ps.setString(3, alamatBersih);
            if (id != 0) {
                ps.setInt(4, id);
            }
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
