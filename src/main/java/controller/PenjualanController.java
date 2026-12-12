package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.DetailPenjualan;
import model.Pelanggan;
import model.Penjualan;

public class PenjualanController {
    /** Menyimpan transaksi, rincian, dan pengurangan stok dalam satu database transaction. */
    public int simpan(Pelanggan pelanggan, String metode, List<DetailPenjualan> keranjang) throws SQLException {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pilih pelanggan.");
        }
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong.");
        }
        long total = keranjang.stream().mapToLong(DetailPenjualan::subtotal).sum();

        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                int id = simpanPenjualan(c, pelanggan.id(), total, metode);
                for (DetailPenjualan d : keranjang) {
                    kurangiStok(c, d);
                    simpanDetail(c, id, d);
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private int simpanPenjualan(Connection c, int idPelanggan, long total, String metode) throws SQLException {
        String sql = "INSERT INTO penjualan (tanggal, id_pelanggan, total_harga, metode_pembayaran) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now().withNano(0)));
            ps.setInt(2, idPelanggan);
            ps.setLong(3, total);
            ps.setString(4, metode);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void kurangiStok(Connection c, DetailPenjualan d) throws SQLException {
        // Syarat stok >= jumlah mencegah stok menjadi minus
        String sql = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.jumlah());
            ps.setInt(2, d.idBarang());
            ps.setInt(3, d.jumlah());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Stok " + d.namaBarang() + " tidak cukup. Transaksi dibatalkan.");
            }
        }
    }

    private void simpanDetail(Connection c, int idPenjualan, DetailPenjualan d) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (id_penjualan, id_barang, jumlah, harga, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPenjualan);
            ps.setInt(2, d.idBarang());
            ps.setInt(3, d.jumlah());
            ps.setLong(4, d.harga());
            ps.setLong(5, d.subtotal());
            ps.executeUpdate();
        }
    }

    /** Transaksi dari tanggal awal sampai akhir (inklusif), terbaru lebih dulu. */
    public List<Penjualan> daftar(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT j.id_penjualan, j.tanggal, p.nama_pelanggan, j.total_harga, j.metode_pembayaran "
                + "FROM penjualan j JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan "
                + "WHERE j.tanggal >= ? AND j.tanggal < ? ORDER BY j.tanggal DESC";
        List<Penjualan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Penjualan(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(),
                            rs.getString(3), rs.getLong(4), rs.getString(5)));
                }
            }
        }
        return hasil;
    }

    public List<DetailPenjualan> detail(int idPenjualan) throws SQLException {
        String sql = "SELECT d.id_barang, b.nama_barang, d.jumlah, d.harga FROM detail_penjualan d "
                + "JOIN barang b ON b.id_barang = d.id_barang WHERE d.id_penjualan = ? ORDER BY d.id_detail";
        List<DetailPenjualan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPenjualan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new DetailPenjualan(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getLong(4)));
                }
            }
        }
        return hasil;
    }
}
