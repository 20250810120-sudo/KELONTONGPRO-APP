package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kategori;
import util.Validasi;

public class KategoriController {
    public List<Kategori> semua() throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_barang ORDER BY nama_kategori";
        List<Kategori> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getInt(1), rs.getString(2)));
            }
        }
        return hasil;
    }

    /** id = 0 berarti kategori baru. */
    public void simpan(int id, String nama) throws SQLException {
        String bersih = Validasi.wajib(nama, "Nama kategori", 50);
        String sql = id == 0
                ? "INSERT INTO kategori_barang (nama_kategori) VALUES (?)"
                : "UPDATE kategori_barang SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bersih);
            if (id != 0) {
                ps.setInt(2, id);
            }
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement("DELETE FROM kategori_barang WHERE id_kategori = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
