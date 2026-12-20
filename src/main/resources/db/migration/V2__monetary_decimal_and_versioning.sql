-- ============================================================================
-- V2: Migrasi tipe moneter DOUBLE -> DECIMAL(15,2) & kolom Optimistic Locking
-- ============================================================================

ALTER TABLE menu
    MODIFY COLUMN harga DECIMAL(15, 2) NOT NULL,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE karyawan
    MODIFY COLUMN gaji DECIMAL(15, 2) NOT NULL;

ALTER TABLE pesanan_dine_in
    MODIFY COLUMN total_harga DECIMAL(15, 2) NOT NULL,
    MODIFY COLUMN uang_bayar DECIMAL(15, 2) NULL,
    MODIFY COLUMN kembalian DECIMAL(15, 2) NULL,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE pesanan_dine_in_detail
    MODIFY COLUMN harga_satuan DECIMAL(15, 2) NULL,
    MODIFY COLUMN subtotal DECIMAL(15, 2) NOT NULL;

ALTER TABLE pesanan_takeaway
    MODIFY COLUMN total_harga DECIMAL(15, 2) NOT NULL,
    MODIFY COLUMN uang_bayar DECIMAL(15, 2) NULL,
    MODIFY COLUMN kembalian DECIMAL(15, 2) NULL,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE pesanan_takeaway_detail
    MODIFY COLUMN harga_satuan DECIMAL(15, 2) NULL,
    MODIFY COLUMN subtotal DECIMAL(15, 2) NOT NULL;

ALTER TABLE pembayaran
    MODIFY COLUMN total_tagihan DECIMAL(15, 2) NOT NULL,
    MODIFY COLUMN uang_bayar DECIMAL(15, 2) NOT NULL,
    MODIFY COLUMN kembalian DECIMAL(15, 2) NOT NULL DEFAULT 0.00;
