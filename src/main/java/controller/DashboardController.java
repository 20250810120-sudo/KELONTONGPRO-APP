package controller;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController {
    /** Urutan hasil: jumlah barang, pelanggan, transaksi, total pendapatan. */
    public long[] ringkasan() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM barang), (SELECT COUNT(*) FROM pelanggan), "
                + "(SELECT COUNT(*) FROM penjualan), (SELECT COALESCE(SUM(total_harga), 0) FROM penjualan)";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new long[] {rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getLong(4)};
        }
    }
}
