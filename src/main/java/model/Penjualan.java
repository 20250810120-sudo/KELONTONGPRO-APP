package model;

import java.time.LocalDateTime;

public record Penjualan(int id, LocalDateTime tanggal, String namaPelanggan, long total, String metode) {
}
