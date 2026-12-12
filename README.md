# KELONTONGPRO
Sistem Informasi Penjualan dan Stok Sembako Toko Kelontong (Java Swing + MySQL).

## Yang perlu dipasang
1. JDK 21 atau lebih baru (disarankan JDK 25, https://adoptium.net). Aktifkan "Add to PATH" dan "Set JAVA_HOME".
2. VS Code + extension **Extension Pack for Java** (Microsoft).
3. XAMPP (https://www.apachefriends.org).
4. Apache Maven 3.9 (opsional, hanya untuk menjalankan lewat terminal).

## Cara menjalankan
1. Ekstrak zip.
2. XAMPP Control Panel: Start **Apache** dan **MySQL**.
3. Buka http://localhost/phpmyadmin, pilih tab **Import**, pilih `database/db_kelontongpro.sql`, klik **Import/Go**.
4. VS Code: File > Open Folder > pilih folder `KELONTONGPRO` (yang berisi `pom.xml`).
5. Tunggu Java selesai memuat dan mengunduh library (butuh internet saat pertama kali).
6. Buka `src/main/java/Main.java`, klik **Run**.

Lewat terminal: `mvn clean compile exec:java`

## Akun login
| Username | Password |
|---|---|
| admin | admin123 |
| kasir | kasir123 |

Kedua akun memiliki akses menu yang sama.

## Koneksi database
Diatur di `src/main/resources/db.properties`. Bawaan XAMPP: user `root`, password kosong, port 3306.
Jika port MySQL Anda 3307, ganti `3306` pada `db.url`.

## Struktur kode
- `config`     koneksi database
- `model`      data (record)
- `controller` query SQL, validasi, dan transaksi
- `view`       tampilan Swing
- `util`       format Rupiah, validasi, tema, hash password

## Mengatasi error
| Error | Solusi |
|---|---|
| Tidak bisa terhubung ke MySQL | Start MySQL di XAMPP, periksa port. |
| Unknown database 'db_kelontongpro' | Import file SQL. |
| Access denied for user 'root' | Isi `db.password` di db.properties. |
| No suitable driver | Library belum terunduh. Ctrl+Shift+P > "Java: Reload Projects", atau jalankan lewat `mvn`. |
| release version 21 not supported | JDK terlalu lama. Pasang JDK 21+. |
| Tombol Run tidak muncul | Ctrl+Shift+P > "Java: Clean Java Language Server Workspace". |
| MySQL XAMPP tidak mau Start | Port 3306 dipakai MySQL lain. Matikan lewat services.msc. |
| Data tidak bisa dihapus | Data sudah dipakai (misalnya barang pernah terjual). Ini disengaja. |

## Checklist uji
- [✓] Login benar dan salah
- [✓ ] Tambah, ubah, hapus, cari barang
- [✓] Tambah, ubah, hapus kategori dan pelanggan
- [✓] Transaksi: stok berkurang, muncul di riwayat dan laporan
- [✓] Jumlah melebihi stok ditolak

Catatan: mengimpor ulang file SQL akan menghapus semua data dan mengisinya dengan data contoh lagi.
