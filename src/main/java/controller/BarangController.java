package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Barang;
import model.Kategori;
import util.Validasi;

public class BarangController {
    /** Kata kunci kosong menampilkan semua barang. */
    public List<Barang> cari(String kata) throws SQLException {
        String sql = "SELECT b.id_barang, b.kode_barang, b.nama_barang, b.id_kategori, k.nama_kategori, "
                + "b.stok, b.harga FROM barang b JOIN kategori_barang k ON k.id_kategori = b.id_kategori "
                + "WHERE b.kode_barang LIKE ? OR b.nama_barang LIKE ? OR k.nama_kategori LIKE ? "
                + "ORDER BY b.kode_barang";
        List<Barang> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, "%" + kata.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Barang(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                            rs.getString(5), rs.getInt(6), rs.getLong(7)));
                }
            }
        }
        return hasil;
    }

    /** id = 0 berarti barang baru. */
    public void simpan(int id, String kode, String nama, Kategori kategori, String stok, String harga)
            throws SQLException {
        String kodeBersih = Validasi.wajib(kode, "Kode barang", 20);
        String namaBersih = Validasi.wajib(nama, "Nama barang", 100);
        if (kategori == null) {
            throw new IllegalArgumentException("Pilih kategori (tambahkan dulu di menu Kategori).");
        }
        int jumlahStok = Validasi.angka(stok, "Stok");
        int nilaiHarga = Validasi.angka(harga, "Harga");
        if (nilaiHarga == 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        String sql = id == 0
                ? "INSERT INTO barang (kode_barang, nama_barang, id_kategori, stok, harga) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE barang SET kode_barang = ?, nama_barang = ?, id_kategori = ?, stok = ?, harga = ? "
                        + "WHERE id_barang = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeBersih);
            ps.setString(2, namaBersih);
            ps.setInt(3, kategori.id());
            ps.setInt(4, jumlahStok);
            ps.setInt(5, nilaiHarga);
            if (id != 0) {
                ps.setInt(6, id);
            }
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement("DELETE FROM barang WHERE id_barang = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
