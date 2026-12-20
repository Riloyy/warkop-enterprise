-- ============================================================================
-- Seed Data Contoh untuk Demo Presentasi UAS — Warkop Nusantara
-- Database: db_warkop (MySQL)
-- Cara menjalankan:
--   mysql -h 127.0.0.1 -u "$DB_USERNAME" -p db_warkop < seed.sql
-- ============================================================================

USE db_warkop;

-- Reset isi tabel secara aman (urutan pembayaran -> detail -> transaksi -> master)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE pembayaran;
TRUNCATE TABLE pesanan_dine_in_detail;
TRUNCATE TABLE pesanan_takeaway_detail;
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
-- 2. DATA MASTER: PELANGGAN (5 Member + 1 contoh Non-Member)
-- Catatan: ID 5 sengaja belum dipakai transaksi agar bisa dipakai demo hapus.
-- ----------------------------------------------------------------------------
INSERT INTO pelanggan (id, nama, no_hp, alamat, tanggal_daftar, tipe_pelanggan) VALUES
(1, 'Budi Santoso',    '081234567890', 'Jl. Ciledug Raya No. 12, Jakarta Selatan', '2026-11-10', 'MEMBER'),
(2, 'Siti Rahmawati',  '081298765432', 'Jl. Petukangan Utara No. 8, Jakarta Selatan', '2026-11-18', 'MEMBER'),
(3, 'Dimas Pratama',   '085611223344', 'Jl. Kebayoran Lama No. 25, Jakarta Selatan', '2026-12-01', 'MEMBER'),
(4, 'Nadia Putri',     '087855667788', 'Jl. Kreo Selatan No. 5, Tangerang', '2026-12-07', 'MEMBER'),
(5, 'Hendra Wijaya',   '081377889900', 'Jl. Bintaro Utama No. 19, Tangerang Selatan', '2026-12-15', 'MEMBER');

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
-- 4. DATA TRANSAKSI: PESANAN DINE-IN (5 transaksi + detail)
-- ----------------------------------------------------------------------------
INSERT INTO pesanan_dine_in
  (id, nomor_pesanan, tanggal_pesanan, pelanggan_id, karyawan_id, menu_id, nomor_meja, jumlah, total_harga, catatan, status_pembayaran, metode_pembayaran, uang_bayar, kembalian)
VALUES
(1, 'DI-18122026-1001', '2026-12-18', 1, 1, 1, 'Meja 01', 2, 12000, 'Gula sedikit, gelas hangat', 'LUNAS', 'TUNAI', 20000, 8000),
(2, 'DI-18122026-1002', '2026-12-18', 2, 2, 3, 'Meja 03', 2, 28000, 'Telur setengah matang, pedas', 'LUNAS', 'QRIS', 28000, 0),
(3, 'DI-18122026-1003', '2026-12-18', 3, 1, 2, 'Meja 05', 3, 42000, 'Es batu normal', 'BELUM_LUNAS', NULL, NULL, NULL),
(4, 'DI-18122026-1004', '2026-12-18', 4, 3, 5, 'Meja 02', 1, 16000, 'Potong jadi 4 bagian', 'BELUM_LUNAS', NULL, NULL, NULL),
(5, 'DI-18122026-1005', '2026-12-18', 1, 2, 6, 'Meja 04', 4, 24000, 'Tanpa sedotan plastik', 'LUNAS', 'TRANSFER', 24000, 0);

INSERT INTO pesanan_dine_in_detail (id, pesanan_dine_in_id, menu_id, nama_menu, harga_satuan, jumlah, subtotal) VALUES
(1, 1, 1, 'Kopi Hitam Tubruk',       6000,  2, 12000),
(2, 2, 3, 'Indomie Goreng Telur',    14000, 2, 28000),
(3, 3, 2, 'Kopi Susu Gula Aren',     14000, 3, 42000),
(4, 4, 5, 'Roti Bakar Cokelat Keju', 16000, 1, 16000),
(5, 5, 6, 'Es Teh Manis Jumbo',      6000,  4, 24000);

-- ----------------------------------------------------------------------------
-- 5. DATA TRANSAKSI: PESANAN TAKEAWAY (5 transaksi + detail)
-- ----------------------------------------------------------------------------
INSERT INTO pesanan_takeaway
  (id, nomor_pesanan, tanggal_pesanan, pelanggan_id, karyawan_id, menu_id, metode_ambil, jumlah, total_harga, catatan, status_pembayaran, metode_pembayaran, uang_bayar, kembalian)
VALUES
(1, 'TA-18122026-2001', '2026-12-18', 2, 2, 2, 'GoFood',        2, 28000, 'Es batu dipisah', 'LUNAS', 'QRIS', 28000, 0),
(2, 'TA-18122026-2002', '2026-12-18', 3, 1, 3, 'Ambil Sendiri', 3, 42000, 'Sertakan sendok & saus', 'BELUM_LUNAS', NULL, NULL, NULL),
(3, 'TA-18122026-2003', '2026-12-18', 4, 3, 4, 'GrabFood',      2, 26000, 'Kuah dipisah dalam plastik', 'LUNAS', 'TRANSFER', 26000, 0),
(4, 'TA-18122026-2004', '2026-12-18', 1, 2, 7, 'ShopeeFood',    2, 30000, 'Keju ekstra di atas', 'BELUM_LUNAS', NULL, NULL, NULL),
(5, 'TA-18122026-2005', '2026-12-18', 3, 1, 1, 'Ambil Sendiri', 3, 18000, 'Cup tahan panas', 'LUNAS', 'TUNAI', 20000, 2000);

INSERT INTO pesanan_takeaway_detail (id, pesanan_takeaway_id, menu_id, nama_menu, harga_satuan, jumlah, subtotal) VALUES
(1, 1, 2, 'Kopi Susu Gula Aren',   14000, 2, 28000),
(2, 2, 3, 'Indomie Goreng Telur',  14000, 3, 42000),
(3, 3, 4, 'Indomie Kuah Soto',     13000, 2, 26000),
(4, 4, 7, 'Pisang Bakar Keju',     15000, 2, 30000),
(5, 5, 1, 'Kopi Hitam Tubruk',     6000,  3, 18000);

-- ----------------------------------------------------------------------------
-- 6. DATA RIWAYAT PEMBAYARAN (6 pembayaran LUNAS dari Dine-In & Takeaway)
-- ----------------------------------------------------------------------------
INSERT INTO pembayaran
  (id, kode_pembayaran, jenis_pesanan, pesanan_id, nomor_pesanan, nama_pelanggan, nama_kasir, metode_pembayaran, total_tagihan, uang_bayar, kembalian, status, waktu_bayar, keterangan)
VALUES
(1, 'PAY-18122026-3001', 'DINE_IN',  1, 'DI-18122026-1001', 'Budi Santoso',   'Andi Pratama',  'TUNAI',    12000, 20000, 8000, 'BERHASIL', '2026-12-18 09:15:00', 'Meja: Meja 01'),
(2, 'PAY-18122026-3002', 'DINE_IN',  2, 'DI-18122026-1002', 'Siti Rahmawati', 'Rina Kusuma',   'QRIS',     28000, 28000, 0,    'BERHASIL', '2026-12-18 10:30:00', 'Meja: Meja 03'),
(3, 'PAY-18122026-3003', 'DINE_IN',  5, 'DI-18122026-1005', 'Budi Santoso',   'Rina Kusuma',   'TRANSFER', 24000, 24000, 0,    'BERHASIL', '2026-12-18 13:45:00', 'Meja: Meja 04'),
(4, 'PAY-18122026-3004', 'TAKEAWAY', 1, 'TA-18122026-2001', 'Siti Rahmawati', 'Rina Kusuma',   'QRIS',     28000, 28000, 0,    'BERHASIL', '2026-12-18 11:20:00', 'Metode: GoFood'),
(5, 'PAY-18122026-3005', 'TAKEAWAY', 3, 'TA-18122026-2003', 'Nadia Putri',    'Fajar Nugroho', 'TRANSFER', 26000, 26000, 0,    'BERHASIL', '2026-12-18 14:10:00', 'Metode: GrabFood'),
(6, 'PAY-18122026-3006', 'TAKEAWAY', 5, 'TA-18122026-2005', 'Dimas Pratama',  'Andi Pratama',  'TUNAI',    18000, 20000, 2000, 'BERHASIL', '2026-12-18 16:05:00', 'Metode: Ambil Sendiri');
