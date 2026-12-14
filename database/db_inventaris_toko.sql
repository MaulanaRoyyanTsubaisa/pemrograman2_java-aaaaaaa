-- =====================================================================
--  Database  : db_inventaris_toko
--  Aplikasi  : Sistem Inventaris Toko Berbasis Java
--  Mata Kuliah Pemrograman II - Pertemuan 11 s.d. 15 dan UAS
--
--  Pertemuan 11 : tabel kategori, supplier, barang, barang_masuk, barang_keluar
--  Pertemuan 12 : perbaikan desain
--                 - tabel user (siapa yang melakukan transaksi)
--                 - id_user pada barang_masuk dan barang_keluar
--                 - tabel riwayat_harga (mencatat perubahan harga barang)
--  UAS          : login dengan password
--                 - kolom password_hash dan salt pada tabel user
--                 - password disimpan sebagai hash PBKDF2-HMAC-SHA256 + salt,
--                   tidak pernah sebagai teks asli
--
--  Akun contoh  : admin / admin123   (admin)
--                 rina  / rina123    (petugas)
--                 budi  / budi123    (petugas)
-- =====================================================================

DROP DATABASE IF EXISTS db_inventaris_toko;
CREATE DATABASE db_inventaris_toko CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_inventaris_toko;

-- ---------------------------------------------------------------------
-- Tabel master
-- ---------------------------------------------------------------------
CREATE TABLE kategori (
    id_kategori   INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE supplier (
    id_supplier   INT AUTO_INCREMENT PRIMARY KEY,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat        VARCHAR(150),
    no_telp       VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE barang (
    id_barang   INT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL,
    id_kategori INT NOT NULL,
    stok        INT NOT NULL DEFAULT 0,
    harga       DECIMAL(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori(id_kategori) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Perbaikan Pertemuan 12: data pengguna yang melakukan transaksi
CREATE TABLE `user` (
    id_user   INT AUTO_INCREMENT PRIMARY KEY,
    nama_user VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    role      ENUM('admin', 'petugas') NOT NULL DEFAULT 'petugas',
    password_hash CHAR(64) NOT NULL,   -- hash PBKDF2-HMAC-SHA256 (hex)
    salt          CHAR(32) NOT NULL    -- salt acak 16 byte (hex), berbeda tiap user
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel transaksi
-- ---------------------------------------------------------------------
CREATE TABLE barang_masuk (
    id_masuk      INT AUTO_INCREMENT PRIMARY KEY,
    id_barang     INT NOT NULL,
    id_supplier   INT NOT NULL,
    id_user       INT NOT NULL,
    tanggal_masuk DATE NOT NULL,
    jumlah        INT NOT NULL,
    CONSTRAINT fk_masuk_barang FOREIGN KEY (id_barang)
        REFERENCES barang(id_barang) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_masuk_supplier FOREIGN KEY (id_supplier)
        REFERENCES supplier(id_supplier) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_masuk_user FOREIGN KEY (id_user)
        REFERENCES `user`(id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE barang_keluar (
    id_keluar      INT AUTO_INCREMENT PRIMARY KEY,
    id_barang      INT NOT NULL,
    id_user        INT NOT NULL,
    tanggal_keluar DATE NOT NULL,
    jumlah         INT NOT NULL,
    CONSTRAINT fk_keluar_barang FOREIGN KEY (id_barang)
        REFERENCES barang(id_barang) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_keluar_user FOREIGN KEY (id_user)
        REFERENCES `user`(id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Perbaikan Pertemuan 12: riwayat perubahan harga barang
-- (diisi otomatis oleh aplikasi saat harga barang diubah)
CREATE TABLE riwayat_harga (
    id_riwayat    INT AUTO_INCREMENT PRIMARY KEY,
    id_barang     INT NOT NULL,
    id_user       INT NULL,
    harga_lama    DECIMAL(12,2) NOT NULL,
    harga_baru    DECIMAL(12,2) NOT NULL,
    tanggal_ubah  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_riwayat_barang FOREIGN KEY (id_barang)
        REFERENCES barang(id_barang) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_riwayat_user FOREIGN KEY (id_user)
        REFERENCES `user`(id_user) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Contoh data
-- ---------------------------------------------------------------------
INSERT INTO kategori (nama_kategori) VALUES
('Makanan'), ('Minuman'), ('Kebutuhan Rumah Tangga'), ('Alat Tulis');

INSERT INTO supplier (nama_supplier, alamat, no_telp) VALUES
('PT Sumber Jaya',      'Jakarta',  '081234567890'),
('CV Makmur Abadi',     'Bandung',  '081298765432'),
('UD Sinar Terang',     'Surabaya', '082134567812'),
('PT Kertas Nusantara', 'Bekasi',   '085712345678');

-- password: admin123, rina123, budi123 (yang disimpan hanya hash + salt)
INSERT INTO `user` (nama_user, username, role, password_hash, salt) VALUES
('Administrator',  'admin', 'admin',
 '45deee35afc2f469511417e407a11a82a723483068301c204a98a5891daca495', 'c29856eaea92bbcedcbcd64462518fc7'),
('Rina Wulandari', 'rina',  'petugas',
 '84e90d1d0ea1c6761afda324f3745344c95ab22d515587247f0d5baeb4e1901a', '813c5dde0e93da013e7b45ac919a8ef0'),
('Budi Santoso',   'budi',  'petugas',
 '186852ad354ab759710877bd6660d46d7e22e8d932f497b218f0438460f6b427', 'e9a1c8c5376bf8eeace67af88e7bb1b1');

-- Stok di bawah sudah memperhitungkan transaksi masuk dan keluar contoh
INSERT INTO barang (nama_barang, id_kategori, stok, harga) VALUES
('Mi Instan Goreng',         1,  65,  3500),
('Air Mineral 600 ml',       2, 140,  3000),
('Kopi Sachet',              2,  80,  1500),
('Biskuit Kelapa',           1,  36,  8500),
('Sabun Cuci Piring 400 ml', 3,  24, 12500),
('Deterjen Bubuk 800 g',     3,  18, 21000),
('Buku Tulis 38 Lembar',     4,  90,  4000),
('Pulpen Hitam',             4, 120,  2500);

INSERT INTO barang_masuk (id_barang, id_supplier, id_user, tanggal_masuk, jumlah) VALUES
(1, 1, 2, '2026-10-28', 20),
(2, 2, 2, '2026-10-28', 50),
(3, 2, 3, '2026-11-02', 40),
(5, 3, 2, '2026-11-03', 12),
(7, 4, 3, '2026-11-05', 50),
(8, 4, 3, '2026-11-05', 60);

INSERT INTO barang_keluar (id_barang, id_user, tanggal_keluar, jumlah) VALUES
(1, 2, '2026-10-28',  5),
(2, 2, '2026-10-28', 10),
(3, 3, '2026-11-04',  8),
(4, 2, '2026-11-06',  4),
(6, 3, '2026-11-07',  2),
(7, 2, '2026-11-09', 10);

INSERT INTO riwayat_harga (id_barang, id_user, harga_lama, harga_baru, tanggal_ubah) VALUES
(1, 1, 3000, 3500, '2026-11-01 09:00:00'),
(5, 1, 11500, 12500, '2026-11-03 10:15:00');
