-- =====================================================================
--  Migrasi UAS: menambahkan login dengan password pada database lama
--  Jalankan HANYA jika database db_inventaris_toko sudah berisi data
--  dan tidak ingin diimpor ulang. Untuk instalasi baru cukup impor
--  db_inventaris_toko.sql.
--
--  Setelah migrasi, akun contoh: admin/admin123, rina/rina123, budi/budi123.
--  Akun lain di-reset ke password "ganti123", segera ganti lewat tab Pengguna.
-- =====================================================================
USE db_inventaris_toko;

ALTER TABLE `user`
    ADD COLUMN password_hash CHAR(64) NOT NULL DEFAULT '' AFTER role,
    ADD COLUMN salt          CHAR(32) NOT NULL DEFAULT '' AFTER password_hash;

-- password default "ganti123" untuk semua akun lama
UPDATE `user` SET
    password_hash = 'ff0430f7a22167eab0c93085de3d6643250ad764f6f84050551898cb41947164',
    salt          = 'ba420ee00443fe541ecb3618c05eafff';

UPDATE `user` SET password_hash = '45deee35afc2f469511417e407a11a82a723483068301c204a98a5891daca495',
                  salt = 'c29856eaea92bbcedcbcd64462518fc7' WHERE username = 'admin';
UPDATE `user` SET password_hash = '84e90d1d0ea1c6761afda324f3745344c95ab22d515587247f0d5baeb4e1901a',
                  salt = '813c5dde0e93da013e7b45ac919a8ef0' WHERE username = 'rina';
UPDATE `user` SET password_hash = '186852ad354ab759710877bd6660d46d7e22e8d932f497b218f0438460f6b427',
                  salt = 'e9a1c8c5376bf8eeace67af88e7bb1b1' WHERE username = 'budi';

ALTER TABLE `user`
    ALTER COLUMN password_hash DROP DEFAULT,
    ALTER COLUMN salt DROP DEFAULT;
