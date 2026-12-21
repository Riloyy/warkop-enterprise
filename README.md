# Warkop Nusantara — Proyek UAS Pemrograman Java Web & Enterprise (PG191)

Aplikasi web enterprise full-stack (**Spring Boot Backend REST API + Spring Web & Thymeleaf Frontend** terintegrasi via `RestTemplate`) untuk pengelolaan operasional warkop: **3 Data Master** dan **2 Data Transaksi** lengkap dengan CRUD, validasi relasi, nomor transaksi otomatis, validasi & pengurangan stok menu, tanggal pesanan yang selalu hari ini, form pemesanan multi-menu (header–detail) dengan panel samping, konfirmasi pembayaran multi-metode (Tunai, QRIS dengan timer 5 menit, Transfer Bank, atau Bayar Nanti) sebelum pesanan disimpan, pemisahan pelanggan Member dan Non-Member, riwayat pembayaran terpusat, unit test, dan koleksi Postman.

## Arsitektur Aplikasi

```
Browser (HTML + Bootstrap 5 + Thymeleaf)
        │  HTTP GET / POST
        ▼
warkop-frontend (Port 8080)
  ├── Controller (@Controller)
  ├── Process (RestTemplate: GET, POST, PUT, DELETE)
  └── Model (Menu, Pelanggan, Karyawan, PesananDineIn, PesananTakeaway, PesananDineInDetail, PesananTakeawayDetail, Pembayaran, GabunganPesanan, Status, ApiResponse)
        │  REST API (JSON)
        ▼
warkop-backend (Port 8090)
  ├── Controller (@RestController)
  ├── Service (Validasi relasi, nomor transaksi otomatis, hitung total harga, validasi & pengurangan stok, tanggal pesanan selalu hari ini, status pembayaran)
  ├── Repository (Spring Data JPA)
  └── Entity (@Entity, @ManyToOne, @OneToMany, @JoinColumn)
        │  JDBC / Hibernate
        ▼
MySQL Database (`db_warkop`)
```

## Rancangan Data (ERD — 3 Master + 2 Transaksi + 2 Detail + 1 Pembayaran)

```mermaid
erDiagram
    MENU ||--o{ PESANAN_DINE_IN : "dipesan di"
    PELANGGAN ||--o{ PESANAN_DINE_IN : "memesan"
    KARYAWAN ||--o{ PESANAN_DINE_IN : "melayani"
    PESANAN_DINE_IN ||--o{ PESANAN_DINE_IN_DETAIL : "berisi"
    PESANAN_DINE_IN ||--o{ PEMBAYARAN : "dicatat di"

    MENU ||--o{ PESANAN_TAKEAWAY : "dipesan di"
    PELANGGAN ||--o{ PESANAN_TAKEAWAY : "memesan"
    KARYAWAN ||--o{ PESANAN_TAKEAWAY : "melayani"
    PESANAN_TAKEAWAY ||--o{ PESANAN_TAKEAWAY_DETAIL : "berisi"
    PESANAN_TAKEAWAY ||--o{ PEMBAYARAN : "dicatat di"

    MENU {
        BIGINT id PK
        VARCHAR nama
        VARCHAR kategori
        DOUBLE harga
        INT stok
    }

    PELANGGAN {
        BIGINT id PK
        VARCHAR nama
        VARCHAR no_hp
        VARCHAR alamat
        DATE tanggal_daftar
        VARCHAR tipe_pelanggan
    }

    KARYAWAN {
        BIGINT id PK
        VARCHAR nama
        VARCHAR jabatan
        VARCHAR no_hp
        DOUBLE gaji
    }

    PESANAN_DINE_IN {
        BIGINT id PK
        VARCHAR nomor_pesanan UK
        DATE tanggal_pesanan
        BIGINT pelanggan_id FK
        BIGINT karyawan_id FK
        BIGINT menu_id FK
        VARCHAR nomor_meja
        INT jumlah
        DOUBLE total_harga
        VARCHAR catatan
        VARCHAR status_pembayaran
        VARCHAR metode_pembayaran
        DOUBLE uang_bayar
        DOUBLE kembalian
    }

    PESANAN_DINE_IN_DETAIL {
        BIGINT id PK
        BIGINT pesanan_dine_in_id FK
        BIGINT menu_id FK
        INT jumlah
        DOUBLE subtotal
    }

    PESANAN_TAKEAWAY {
        BIGINT id PK
        VARCHAR nomor_pesanan UK
        DATE tanggal_pesanan
        BIGINT pelanggan_id FK
        BIGINT karyawan_id FK
        BIGINT menu_id FK
        VARCHAR metode_ambil
        INT jumlah
        DOUBLE total_harga
        VARCHAR catatan
        VARCHAR status_pembayaran
        VARCHAR metode_pembayaran
        DOUBLE uang_bayar
        DOUBLE kembalian
    }

    PESANAN_TAKEAWAY_DETAIL {
        BIGINT id PK
        BIGINT pesanan_takeaway_id FK
        BIGINT menu_id FK
        INT jumlah
        DOUBLE subtotal
    }

    PEMBAYARAN {
        BIGINT id PK
        VARCHAR kode_pembayaran UK
        VARCHAR jenis_pesanan
        BIGINT pesanan_id
        VARCHAR nomor_pesanan
        VARCHAR nama_pelanggan
        VARCHAR nama_kasir
        VARCHAR metode_pembayaran
        DOUBLE total_tagihan
        DOUBLE uang_bayar
        DOUBLE kembalian
        VARCHAR status
        DATETIME waktu_bayar
        VARCHAR keterangan
    }
```

## Cara Menjalankan Aplikasi

### Prasyarat
- JDK 17 atau 21
- Apache Maven
- MySQL (XAMPP / Homebrew MySQL) aktif di `localhost:3306` (`user: root`, password sesuaikan dengan MySQL kamu di `src/main/resources/application.properties` — bawaan repo: `210802`)
- (Opsional, Linux/WSL) skrip `start-app.sh` untuk menjalankan backend & frontend sekaligus — sesuaikan variabel `PROJECT_DIR` di dalamnya terlebih dahulu.

### 1. Jalankan Backend (Port `8090`)
```bash
mvn clean test
mvn spring-boot:run
```
Database `db_warkop` dan 8 tabel (`menu`, `pelanggan`, `karyawan`, `pesanan_dine_in`, `pesanan_takeaway`, `pesanan_dine_in_detail`, `pesanan_takeaway_detail`, `pembayaran`) dibuat otomatis oleh Hibernate (`createDatabaseIfNotExist=true` & `ddl-auto=update`). Tanggal setiap pesanan baru selalu hari ini (tanggal dari input diabaikan), stok menu berkurang otomatis saat pesanan disimpan dan kembali saat pesanan diubah/dihapus. Pesanan yang dibayar langsung (Tunai, QRIS, atau Transfer) tersimpan berstatus `LUNAS` dan tercatat otomatis di tabel `pembayaran`, sedangkan pilihan Bayar Nanti tersimpan berstatus `BELUM_LUNAS` dan dapat dilunasi belakangan dari daftar transaksi.

### 2. Jalankan Frontend (Port `8080`)
Buka terminal baru:
```bash
cd warkop-frontend
mvn clean test
mvn spring-boot:run
```
Buka browser ke:
- **Aplikasi Web:** **http://localhost:8080**
- **Interactive Code Graph & 3D Isometric Visualizer:** **http://localhost:8080/arc/** (`#/flows/pesan-dinein/1`, `#/iso/stok-kurang/1`, `#/map`, `#/code`)

Alur pemesanan di frontend:
- Menu **Dine-In / Takeaway** pada bilah atas langsung membuka halaman **Buat Pesanan** (`/pesanan-dine-in/add`, `/pesanan-takeaway/add`).
- Pelanggan cukup mengetik nama (pelanggan baru dibuat otomatis sebagai **Non-Member** dan dapat di-upgrade menjadi Member dari halaman Pelanggan; pendaftaran Member terdaftar dilakukan terpisah lewat **Tambah Member**), karyawan dipilih dari dropdown nama, lalu klik kartu menu di panel samping untuk menambahkan menu ke daftar pesanan (`+` / `−` / `Hapus`), dengan perkiraan total yang ter-update langsung. Input angka rupiah memakai titik ribuan otomatis.
- Saat tombol **Buat Pesanan** diklik, pesanan **belum disimpan** — muncul modal pembayaran dengan pilihan metode **Tunai** (input uang diterima + hitung kembalian otomatis), **QRIS** (kode QR dinamis sesuai nominal dengan hitung mundur 5 menit), **Transfer Bank** (info rekening BCA/Mandiri + tombol salin nomor), dan **Bayar Nanti** (simpan sebagai Belum Lunas). Tiga tombol di bawahnya: tombol utama menyesuaikan metode yang dipilih (pesanan disimpan lalu masuk ke daftar transaksi, berstatus Lunas atau Belum Lunas sesuai pilihan), **Ubah** (kembali ke form dengan data terakhir tetap utuh), **Batal** (form dikosongkan lagi). Jika timer QRIS habis, tombol utama dinonaktifkan sampai pesanan diubah.
- Daftar transaksi menampilkan **satu baris per transaksi** (header beserta seluruh item `details` multi-menu yang tersimpan di `pesanan_dine_in_detail` / `pesanan_takeaway_detail`), dengan menu tampil sebagai chip `Nama × jumlah`, jumlah dan total gabungan, status **Lunas · metode** / **Belum Lunas**, serta tombol **Bayar** / **Info Bayar** (buka modal pembayaran multi-metode, termasuk ringkasan untuk pesanan yang sudah lunas), **Struk**, **Detail**, **Ubah**, dan **Hapus**. Pembayaran yang lunas tercatat otomatis di halaman **Riwayat Pembayaran** (`/pembayaran/`) dan dapat difilter per metode (Tunai, QRIS, Transfer).

### 3. Muat Data Contoh Demo (`seed.sql`)
Untuk mengisi database dengan data contoh siap presentasi (`8 Menu`, `5 Pelanggan`, `4 Karyawan`, `5 Pesanan Dine-In`, `5 Pesanan Takeaway`, `6 Riwayat Pembayaran`):
```bash
mysql -h 127.0.0.1 -u root -p210802 db_warkop < seed.sql
```

### 4. Pengujian API di Postman
Import file `warkop.postman_collection.json` ke Postman (`baseUrl = http://localhost:8090`). Urutan uji:
1. Tambah data master terlebih dahulu (`Menu`, `Pelanggan`, `Karyawan`).
2. Uji CRUD transaksi `Pesanan Dine-In` (`/pesanan-dine-in/...`) dan `Pesanan Takeaway` (`/pesanan-takeaway/...`), termasuk skenario error relasi tidak ditemukan (`400 Bad Request`).
3. Uji `Riwayat Pembayaran` (`GET /pembayaran/getAll`, `GET /pembayaran/getById/{id}`, `GET /pembayaran/by-pesanan?jenis={DINE_IN/TAKEAWAY}&pesananId={id}`).

### 5. Bahan Presentasi UAS
- Slide Presentasi: `Presentasi_UAS_Warkop_Nusantara.pptx`
- Panduan Demo & Tanya Jawab Kelompok: `PANDUAN_PRESENTASI_UAS.md`
- Visualisasi Interaktif Alur & Arsitektur 3D (`/arc`): `http://localhost:8080/arc/` (9 skenario alur end-to-end dengan kode asli & animasi 3D isometric)

## Daftar Endpoint Backend (Port `8090`)

| Modul | Endpoint |
| :--- | :--- |
| **Menu** | `GET /menu/getAll`, `GET /menu/getById/{id}`, `POST /menu/add`, `PUT /menu/update/{id}`, `DELETE /menu/deleteById/{id}` |
| **Pelanggan** | `GET /pelanggan/getAll`, `GET /pelanggan/getById/{id}`, `POST /pelanggan/add`, `PUT /pelanggan/update/{id}`, `DELETE /pelanggan/deleteById/{id}` |
| **Karyawan** | `GET /karyawan/getAll`, `GET /karyawan/getById/{id}`, `POST /karyawan/add`, `PUT /karyawan/update/{id}`, `DELETE /karyawan/deleteById/{id}` |
| **Pesanan Dine-In** | `GET /pesanan-dine-in/getAll`, `GET /pesanan-dine-in/getById/{id}`, `POST /pesanan-dine-in/add`, `PUT /pesanan-dine-in/update/{id}`, `PUT /pesanan-dine-in/bayar/{id}`, `DELETE /pesanan-dine-in/deleteById/{id}` |
| **Pesanan Takeaway** | `GET /pesanan-takeaway/getAll`, `GET /pesanan-takeaway/getById/{id}`, `POST /pesanan-takeaway/add`, `PUT /pesanan-takeaway/update/{id}`, `PUT /pesanan-takeaway/bayar/{id}`, `DELETE /pesanan-takeaway/deleteById/{id}` |
| **Pembayaran** | `GET /pembayaran/getAll`, `GET /pembayaran/getById/{id}`, `GET /pembayaran/by-pesanan?jenis={DINE_IN/TAKEAWAY}&pesananId={id}` |
