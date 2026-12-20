-- ============================================================================
-- V1: Initial Schema untuk Warkop Nusantara (Standardized & Indexed)
-- ============================================================================

CREATE TABLE IF NOT EXISTS menu (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(120) NOT NULL,
    kategori VARCHAR(60),
    harga DOUBLE NOT NULL,
    stok INT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_menu_kategori (kategori),
    INDEX idx_menu_nama (nama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pelanggan (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(120) NOT NULL,
    no_hp VARCHAR(30) NOT NULL,
    alamat VARCHAR(255),
    tanggal_daftar DATE,
    tipe_pelanggan VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_pelanggan_tipe (tipe_pelanggan),
    INDEX idx_pelanggan_nama (nama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS karyawan (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(120) NOT NULL,
    jabatan VARCHAR(60),
    no_hp VARCHAR(30) NOT NULL,
    gaji DOUBLE NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_karyawan_jabatan (jabatan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pesanan_dine_in (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nomor_pesanan VARCHAR(40) NOT NULL,
    tanggal_pesanan DATE NOT NULL,
    pelanggan_id BIGINT NOT NULL,
    karyawan_id BIGINT NOT NULL,
    menu_id BIGINT,
    nomor_meja VARCHAR(50) NOT NULL,
    jumlah INT NOT NULL,
    total_harga DOUBLE NOT NULL,
    catatan VARCHAR(255),
    status_pembayaran VARCHAR(20) NOT NULL DEFAULT 'BELUM_LUNAS',
    metode_pembayaran VARCHAR(20),
    uang_bayar DOUBLE,
    kembalian DOUBLE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_pesanan_dine_in_nomor (nomor_pesanan),
    INDEX idx_dine_in_status (status_pembayaran),
    INDEX idx_dine_in_tanggal (tanggal_pesanan),
    INDEX idx_dine_in_pelanggan (pelanggan_id),
    INDEX idx_dine_in_karyawan (karyawan_id),
    CONSTRAINT fk_dine_in_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id),
    CONSTRAINT fk_dine_in_karyawan FOREIGN KEY (karyawan_id) REFERENCES karyawan (id),
    CONSTRAINT fk_dine_in_menu FOREIGN KEY (menu_id) REFERENCES menu (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pesanan_dine_in_detail (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pesanan_dine_in_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    nama_menu VARCHAR(120),
    harga_satuan DOUBLE,
    jumlah INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_dine_in_detail_order (pesanan_dine_in_id),
    INDEX idx_dine_in_detail_menu (menu_id),
    CONSTRAINT fk_dine_in_detail_order FOREIGN KEY (pesanan_dine_in_id) REFERENCES pesanan_dine_in (id) ON DELETE CASCADE,
    CONSTRAINT fk_dine_in_detail_menu FOREIGN KEY (menu_id) REFERENCES menu (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pesanan_takeaway (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nomor_pesanan VARCHAR(40) NOT NULL,
    tanggal_pesanan DATE NOT NULL,
    pelanggan_id BIGINT NOT NULL,
    karyawan_id BIGINT NOT NULL,
    menu_id BIGINT,
    metode_ambil VARCHAR(50) NOT NULL,
    jumlah INT NOT NULL,
    total_harga DOUBLE NOT NULL,
    catatan VARCHAR(255),
    status_pembayaran VARCHAR(20) NOT NULL DEFAULT 'BELUM_LUNAS',
    metode_pembayaran VARCHAR(20),
    uang_bayar DOUBLE,
    kembalian DOUBLE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_pesanan_takeaway_nomor (nomor_pesanan),
    INDEX idx_takeaway_status (status_pembayaran),
    INDEX idx_takeaway_tanggal (tanggal_pesanan),
    INDEX idx_takeaway_pelanggan (pelanggan_id),
    INDEX idx_takeaway_karyawan (karyawan_id),
    CONSTRAINT fk_takeaway_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id),
    CONSTRAINT fk_takeaway_karyawan FOREIGN KEY (karyawan_id) REFERENCES karyawan (id),
    CONSTRAINT fk_takeaway_menu FOREIGN KEY (menu_id) REFERENCES menu (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pesanan_takeaway_detail (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pesanan_takeaway_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    nama_menu VARCHAR(120),
    harga_satuan DOUBLE,
    jumlah INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_takeaway_detail_order (pesanan_takeaway_id),
    INDEX idx_takeaway_detail_menu (menu_id),
    CONSTRAINT fk_takeaway_detail_order FOREIGN KEY (pesanan_takeaway_id) REFERENCES pesanan_takeaway (id) ON DELETE CASCADE,
    CONSTRAINT fk_takeaway_detail_menu FOREIGN KEY (menu_id) REFERENCES menu (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pembayaran (
    id BIGINT NOT NULL AUTO_INCREMENT,
    kode_pembayaran VARCHAR(40) NOT NULL,
    jenis_pesanan VARCHAR(20) NOT NULL,
    pesanan_id BIGINT,
    nomor_pesanan VARCHAR(40) NOT NULL,
    nama_pelanggan VARCHAR(120),
    nama_kasir VARCHAR(120),
    metode_pembayaran VARCHAR(20) NOT NULL,
    total_tagihan DOUBLE NOT NULL,
    uang_bayar DOUBLE NOT NULL,
    kembalian DOUBLE NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'BERHASIL',
    waktu_bayar DATETIME(6) NOT NULL,
    keterangan VARCHAR(255),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_pembayaran_kode (kode_pembayaran),
    INDEX idx_pembayaran_metode (metode_pembayaran),
    INDEX idx_pembayaran_pesanan (jenis_pesanan, pesanan_id),
    INDEX idx_pembayaran_waktu (waktu_bayar)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
