CREATE DATABASE IF NOT EXISTS si_koperasi;
USE si_koperasi;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20),
    jenis ENUM('UMUM','ANGGOTA') NOT NULL,
    no_anggota VARCHAR(20) UNIQUE NULL,
    tgl_daftar DATE NULL
);

CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama VARCHAR(100) NOT NULL
);

CREATE TABLE produk (
    kode_produk VARCHAR(10) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    harga DECIMAL(12,2) NOT NULL,
    stok DECIMAL(10,2) NOT NULL,
    jenis ENUM('SATUAN','TIMBANG') NOT NULL,
    kemasan VARCHAR(20) NULL,
    min_berat_kg DECIMAL(4,2) NULL
);

CREATE TABLE penjualan (
    no_penjualan VARCHAR(20) PRIMARY KEY,
    tanggal DATETIME NOT NULL,
    id_pelanggan INT NOT NULL,
    id_petugas INT NOT NULL,
    subtotal DECIMAL(12,2),
    diskon DECIMAL(12,2),
    total_bayar DECIMAL(12,2),
    status VARCHAR(15) DEFAULT 'LUNAS',
    jatuh_tempo DATE NULL,
    tgl_bayar DATE NULL,
    denda DECIMAL(12,2) DEFAULT 0,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan) ON DELETE RESTRICT,
    FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas) ON DELETE RESTRICT
);

CREATE TABLE detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    no_penjualan VARCHAR(20) NOT NULL,
    kode_produk VARCHAR(10) NOT NULL,
    jumlah DECIMAL(10,2) NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (no_penjualan) REFERENCES penjualan(no_penjualan) ON DELETE CASCADE,
    FOREIGN KEY (kode_produk) REFERENCES produk(kode_produk) ON DELETE RESTRICT
);

INSERT INTO petugas (username, password, nama) VALUES ('kasir01', 'kasir123', 'Jihad Al Qudsi');
INSERT INTO pelanggan (nama, no_hp, jenis, no_anggota, tgl_daftar) VALUES
    ('Budi Santoso', '081234567890', 'ANGGOTA', 'KP-0001', '2026-09-01'),
    ('Siti Aminah', '085212345678', 'ANGGOTA', 'KP-0002', '2026-09-03'),
    ('Rudi Hartono', '081398765432', 'UMUM', NULL, NULL);
INSERT INTO pelanggan (nama, no_hp, jenis, no_anggota, tgl_daftar) VALUES
    ('Dewi Lestari', '082245671230', 'ANGGOTA', 'KP-0003', '2026-09-05'),
    ('Andi Wijaya', '087711223344', 'UMUM', NULL, NULL),
    ('Nur Aini', '081955667788', 'UMUM', NULL, NULL);
INSERT INTO produk VALUES
    ('P-001', 'Beras Premium', 14000, 50, 'TIMBANG', NULL, 0.1),
    ('P-014', 'Buku Tulis A5', 6000, 120, 'SATUAN', 'pcs', NULL),
    ('P-020', 'Pulpen Gel', 3500, 200, 'SATUAN', 'pcs', NULL);
