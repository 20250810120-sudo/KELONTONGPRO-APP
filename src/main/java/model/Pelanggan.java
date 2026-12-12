package model;

public record Pelanggan(int id, String nama, String noHp, String alamat) {
    @Override
    public String toString() {
        return nama;
    }
}
