package util;

/** Validasi input. Kesalahan dilempar sebagai IllegalArgumentException. */
public final class Validasi {
    private Validasi() {
    }

    public static String wajib(String nilai, String label, int maks) {
        String hasil = nilai.trim();
        if (hasil.isEmpty()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong.");
        }
        if (hasil.length() > maks) {
            throw new IllegalArgumentException(label + " maksimal " + maks + " karakter.");
        }
        return hasil;
    }

    public static int angka(String nilai, String label) {
        try {
            int hasil = Integer.parseInt(nilai.trim());
            if (hasil >= 0) {
                return hasil;
            }
        } catch (NumberFormatException e) {
            // pesan yang sama dengan angka negatif, ditangani di bawah
        }
        throw new IllegalArgumentException(label + " harus berupa angka bulat 0 atau lebih (tanpa titik).");
    }
}
