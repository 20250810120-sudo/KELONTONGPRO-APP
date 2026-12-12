package model;

public record Barang(int id, String kode, String nama, int idKategori, String namaKategori,
        int stok, long harga) {
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
