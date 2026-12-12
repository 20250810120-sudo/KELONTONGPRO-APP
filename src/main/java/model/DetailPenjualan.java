package model;

public record DetailPenjualan(int idBarang, String namaBarang, int jumlah, long harga) {
    public long subtotal() {
        return harga * jumlah;
    }
}
