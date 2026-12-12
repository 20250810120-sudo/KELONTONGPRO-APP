-- KELONTONGPRO. PERHATIAN: import ulang akan menghapus dan membuat ulang semua tabel.
CREATE DATABASE IF NOT EXISTS db_kelontongpro CHARACTER SET utf8mb4;
USE db_kelontongpro;

DROP TABLE IF EXISTS detail_penjualan;
DROP TABLE IF EXISTS penjualan;
DROP TABLE IF EXISTS barang;
DROP TABLE IF EXISTS kategori_barang;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS pengguna;

CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    CHAR(64)     NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan   INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp          VARCHAR(20)  NOT NULL,
    alamat         VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kategori_barang (
    id_kategori   INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE barang (
    id_barang   INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(20)   NOT NULL UNIQUE,
    nama_barang VARCHAR(100)  NOT NULL,
    id_kategori INT           NOT NULL,
    stok        INT           NOT NULL DEFAULT 0,
    harga       DECIMAL(15,0) NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES kategori_barang (id_kategori)
) ENGINE=InnoDB;

CREATE TABLE penjualan (
    id_penjualan      INT AUTO_INCREMENT PRIMARY KEY,
    tanggal           DATETIME      NOT NULL,
    id_pelanggan      INT           NOT NULL,
    total_harga       DECIMAL(15,0) NOT NULL,
    metode_pembayaran VARCHAR(30)   NOT NULL,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan INT           NOT NULL,
    id_barang    INT           NOT NULL,
    jumlah       INT           NOT NULL,
    harga        DECIMAL(15,0) NOT NULL,
    subtotal     DECIMAL(15,0) NOT NULL,
    FOREIGN KEY (id_penjualan) REFERENCES penjualan (id_penjualan) ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES barang (id_barang)
) ENGINE=InnoDB;

-- Akun login: admin / admin123 dan kasir / kasir123
INSERT INTO pengguna (username, password, nama, role) VALUES
('admin', SHA2('admin123', 256), 'Administrator', 'Admin'),
('kasir', SHA2('kasir123', 256), 'Siti Kasir', 'Kasir');

INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat) VALUES
('Pelanggan Umum', '-', '-'),
('Budi Santoso', '081234567890', 'Jl. Melati No. 12'),
('Ani Wijaya', '085712345678', 'Jl. Kenanga No. 5'),
('Joko Susilo', '087812341234', 'Gang Mawar RT 03');

INSERT INTO kategori_barang (nama_kategori) VALUES
('Beras'), ('Minyak Goreng'), ('Gula & Garam'), ('Mie Instan'), ('Minuman');

INSERT INTO barang (kode_barang, nama_barang, id_kategori, stok, harga) VALUES
('BRG001', 'Beras Premium 5 kg', 1, 25, 78000),
('BRG002', 'Beras Medium 5 kg', 1, 8, 68000),
('BRG003', 'Minyak Goreng 1 L', 2, 40, 19000),
('BRG004', 'Gula Pasir 1 kg', 3, 30, 18000),
('BRG005', 'Garam Dapur 500 g', 3, 5, 6000),
('BRG006', 'Mie Instan Goreng', 4, 120, 3500),
('BRG007', 'Mie Instan Kuah', 4, 96, 3300),
('BRG008', 'Teh Celup isi 25', 5, 18, 7500),
('BRG009', 'Air Mineral 600 ml', 5, 7, 4000);

INSERT INTO penjualan (tanggal, id_pelanggan, total_harga, metode_pembayaran) VALUES
('2026-12-08 09:15:00', 2, 97000, 'Tunai'),
('2026-12-09 16:40:00', 1, 35000, 'QRIS');

INSERT INTO detail_penjualan (id_penjualan, id_barang, jumlah, harga, subtotal) VALUES
(1, 1, 1, 78000, 78000),
(1, 3, 1, 19000, 19000),
(2, 6, 10, 3500, 35000);
