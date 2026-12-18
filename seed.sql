-- ============================================================================
-- Seed Data Contoh untuk Demo Presentasi UAS — Warkop Nusantara
-- Database: db_warkop (MySQL)
-- Cara menjalankan:
--   mysql -h 127.0.0.1 -u root -p210802 db_warkop < seed.sql
-- ============================================================================

USE db_warkop;

-- Reset isi tabel secara aman (urutan transaksi -> master)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE pesanan_dine_in;
TRUNCATE TABLE pesanan_takeaway;
TRUNCATE TABLE menu;
TRUNCATE TABLE pelanggan;
TRUNCATE TABLE karyawan;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. DATA MASTER: MENU (8 item)
-- Catatan: ID 8 sengaja belum dipakai transaksi agar bisa dipakai demo hapus.
-- ----------------------------------------------------------------------------
INSERT INTO menu (id, nama, kategori, harga, stok) VALUES
(1, 'Kopi Hitam Tubruk',      'Kopi',          6000,  50),
(2, 'Kopi Susu Gula Aren',    'Kopi',          14000, 40),
(3, 'Indomie Goreng Telur',   'Mie & Makanan', 14000, 35),
(4, 'Indomie Kuah Soto',      'Mie & Makanan', 13000, 30),
(5, 'Roti Bakar Cokelat Keju','Camilan',       16000, 25),
(6, 'Es Teh Manis Jumbo',     'Non-Kopi',      6000,  60),
(7, 'Pisang Bakar Keju',      'Camilan',       15000, 20),
(8, 'Susu Jahe Hangat',       'Non-Kopi',      10000, 25);

-- ----------------------------------------------------------------------------
-- 2. DATA MASTER: PELANGGAN (5 orang)
-- Catatan: ID 5 sengaja belum dipakai transaksi agar bisa dipakai demo hapus.
-- ----------------------------------------------------------------------------
INSERT INTO pelanggan (id, nama, no_hp, alamat, tanggal_daftar) VALUES
(1, 'Budi Santoso',    '081234567890', 'Jl. Ciledug Raya No. 12, Jakarta Selatan', '2026-11-10'),
(2, 'Siti Rahmawati',  '081298765432', 'Jl. Petukangan Utara No. 8, Jakarta Selatan', '2026-11-18'),
(3, 'Dimas Pratama',   '085611223344', 'Jl. Kebayoran Lama No. 25, Jakarta Selatan', '2026-12-01'),
(4, 'Nadia Putri',     '087855667788', 'Jl. Kreo Selatan No. 5, Tangerang', '2026-12-07'),
(5, 'Hendra Wijaya',   '081377889900', 'Jl. Bintaro Utama No. 19, Tangerang Selatan', '2026-12-15');

-- ----------------------------------------------------------------------------
-- 3. DATA MASTER: KARYAWAN (4 orang)
-- Catatan: ID 4 sengaja belum dipakai transaksi agar bisa dipakai demo hapus.
-- ----------------------------------------------------------------------------
INSERT INTO karyawan (id, nama, jabatan, no_hp, gaji) VALUES
(1, 'Andi Pratama',  'Barista', '081345678901', 3400000),
(2, 'Rina Kusuma',   'Kasir',   '081399887766', 3100000),
(3, 'Fajar Nugroho', 'Dapur',   '085233445566', 3500000),
(4, 'Dewi Lestari',  'Kasir',   '081266554433', 3000000);

-- ----------------------------------------------------------------------------
-- 4. DATA TRANSAKSI: PESANAN DINE-IN (5 transaksi)
-- total_harga = harga menu * jumlah
-- ----------------------------------------------------------------------------
INSERT INTO pesanan_dine_in
  (id, nomor_pesanan, tanggal_pesanan, pelanggan_id, karyawan_id, menu_id, nomor_meja, jumlah, total_harga, catatan, status_pembayaran)
VALUES
(1, 'DI-18122026-1001', '2026-12-18', 1, 1, 1, 'Meja 01', 2, 12000, 'Gula sedikit, gelas hangat', 'LUNAS'),
(2, 'DI-18122026-1002', '2026-12-18', 2, 2, 3, 'Meja 03', 2, 28000, 'Telur setengah matang, pedas', 'LUNAS'),
(3, 'DI-18122026-1003', '2026-12-18', 3, 1, 2, 'Meja 05', 3, 42000, 'Es batu normal', 'BELUM_LUNAS'),
(4, 'DI-18122026-1004', '2026-12-18', 4, 3, 5, 'Meja 02', 1, 16000, 'Potong jadi 4 bagian', 'BELUM_LUNAS'),
(5, 'DI-18122026-1005', '2026-12-18', 1, 2, 6, 'Meja 04', 4, 24000, 'Tanpa sedotan plastik', 'LUNAS');

-- ----------------------------------------------------------------------------
-- 5. DATA TRANSAKSI: PESANAN TAKEAWAY (5 transaksi)
-- total_harga = harga menu * jumlah
-- ----------------------------------------------------------------------------
INSERT INTO pesanan_takeaway
  (id, nomor_pesanan, tanggal_pesanan, pelanggan_id, karyawan_id, menu_id, metode_ambil, jumlah, total_harga, catatan, status_pembayaran)
VALUES
(1, 'TA-18122026-2001', '2026-12-18', 2, 2, 2, 'GoFood',        2, 28000, 'Es batu dipisah', 'LUNAS'),
(2, 'TA-18122026-2002', '2026-12-18', 3, 1, 3, 'Ambil Sendiri', 3, 42000, 'Sertakan sendok & saus', 'BELUM_LUNAS'),
(3, 'TA-18122026-2003', '2026-12-18', 4, 3, 4, 'GrabFood',      2, 26000, 'Kuah dipisah dalam plastik', 'LUNAS'),
(4, 'TA-18122026-2004', '2026-12-18', 1, 2, 7, 'ShopeeFood',    2, 30000, 'Keju ekstra di atas', 'BELUM_LUNAS'),
(5, 'TA-18122026-2005', '2026-12-18', 3, 1, 1, 'Ambil Sendiri', 3, 18000, 'Cup tahan panas', 'LUNAS');
