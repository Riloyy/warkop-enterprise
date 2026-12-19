# Warkop Nusantara — Proyek UAS Pemrograman Java Web & Enterprise (PG191)

Aplikasi web enterprise full-stack (**Spring Boot Backend REST API + Spring Web & Thymeleaf Frontend** terintegrasi via `RestTemplate`) untuk pengelolaan operasional warkop: **3 Data Master** dan **2 Data Transaksi** lengkap dengan CRUD, validasi relasi, nomor transaksi otomatis, validasi & pengurangan stok menu, tanggal pesanan yang selalu hari ini, form pemesanan multi-menu dengan panel samping, konfirmasi pembayaran QRIS (timer 5 menit) sebelum pesanan disimpan, daftar transaksi gabungan per transaksi, unit test, dan koleksi Postman.

## Arsitektur Aplikasi

```
Browser (HTML + Bootstrap 5 + Thymeleaf)
        │  HTTP GET / POST
        ▼
warkop-frontend (Port 8080)
  ├── Controller (@Controller)
  ├── Process (RestTemplate: GET, POST, PUT, DELETE)
  └── Model (Menu, Pelanggan, Karyawan, PesananDineIn, PesananTakeaway, PesananDineInDetail, PesananTakeawayDetail, GabunganPesanan, Status, ApiResponse)
        │  REST API (JSON)
        ▼
warkop-enterprise Backend (Port 8090)
  ├── Controller (@RestController)
  ├── Service (Validasi relasi, nomor transaksi otomatis, hitung total harga, validasi & pengurangan stok, tanggal pesanan selalu hari ini, status pembayaran)
  ├── Repository (Spring Data JPA)
  └── Entity (@Entity, @ManyToOne, @JoinColumn)
        │  JDBC / Hibernate
        ▼
MySQL Database (`db_warkop`)
```

## Rancangan Data (ERD — 3 Master + 2 Transaksi + 2 Detail)

```mermaid
erDiagram
    MENU ||--o{ PESANAN_DINE_IN : "dipesan di"
    PELANGGAN ||--o{ PESANAN_DINE_IN : "memesan"
    KARYAWAN ||--o{ PESANAN_DINE_IN : "melayani"
    PESANAN_DINE_IN ||--o{ PESANAN_DINE_IN_DETAIL : "berisi"

    MENU ||--o{ PESANAN_TAKEAWAY : "dipesan di"
    PELANGGAN ||--o{ PESANAN_TAKEAWAY : "memesan"
    KARYAWAN ||--o{ PESANAN_TAKEAWAY : "melayani"
    PESANAN_TAKEAWAY ||--o{ PESANAN_TAKEAWAY_DETAIL : "berisi"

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
    }

    PESANAN_TAKEAWAY_DETAIL {
        BIGINT id PK
        BIGINT pesanan_takeaway_id FK
        BIGINT menu_id FK
        INT jumlah
        DOUBLE subtotal
    }
```

## Cara Menjalankan Aplikasi

### Prasyarat
- JDK 17 atau 21
- Apache Maven
- MySQL (XAMPP / Homebrew MySQL) aktif di `localhost:3306` (`user: root`, `password: 210802` — sesuai `src/main/resources/application.properties`)
- (Opsional, Linux/WSL) skrip `start-app.sh` untuk menjalankan backend & frontend sekaligus — sesuaikan variabel `PROJECT_DIR` di dalamnya terlebih dahulu.

### 1. Jalankan Backend (Port `8090`)
```bash
mvn clean test
mvn spring-boot:run
```
Database `db_warkop` dan 7 tabel (`menu`, `pelanggan`, `karyawan`, `pesanan_dine_in`, `pesanan_takeaway`, `pesanan_dine_in_detail`, `pesanan_takeaway_detail`) dibuat otomatis oleh Hibernate (`createDatabaseIfNotExist=true` & `ddl-auto=update`). Tanggal setiap pesanan baru selalu hari ini (tanggal dari input diabaikan), stok menu berkurang otomatis saat pesanan disimpan dan kembali saat pesanan diubah/dihapus, dan status pembayaran baru selalu `BELUM_LUNAS`.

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
- Pelanggan cukup mengetik nama (pelanggan baru dibuat otomatis), karyawan dipilih dari dropdown nama, lalu klik kartu menu di panel samping untuk menambahkan menu ke daftar pesanan (`+` / `−` / `Hapus`), dengan perkiraan total yang ter-update langsung. Input angka rupiah memakai titik ribuan otomatis.
- Saat tombol **Buat Pesanan** diklik, pesanan **belum disimpan** — muncul modal QRIS dengan hitung mundur 5 menit dan tiga tombol di bawahnya: **Berhasil** (pesanan disimpan lalu masuk ke daftar transaksi), **Ubah** (kembali ke form dengan data terakhir tetap utuh), **Batal** (form dikosongkan lagi). Jika timer habis, tombol Berhasil dinonaktifkan sampai pesanan diubah.
- Daftar transaksi menampilkan **satu baris per transaksi** (baris-baris dengan pelanggan, karyawan, tanggal, dan konteks yang sama digabung memakai model `GabunganPesanan`), dengan menu tampil sebagai chip `Nama × jumlah`, jumlah dan total gabungan, status **Lunas / Belum Lunas**, serta tombol **QRIS** (buka modal pembayaran, termasuk untuk pesanan yang sudah lunas), **Struk**, **Detail**, **Ubah**, dan **Hapus**.

### 3. Muat Data Contoh Demo (`seed.sql`)
Untuk mengisi database dengan data contoh siap presentasi (`8 Menu`, `5 Pelanggan`, `4 Karyawan`, `5 Pesanan Dine-In`, `5 Pesanan Takeaway`):
```bash
mysql -h 127.0.0.1 -u root -p210802 db_warkop < seed.sql
```

### 4. Pengujian API di Postman
Import file `warkop.postman_collection.json` ke Postman (`baseUrl = http://localhost:8090`). Urutan uji:
1. Tambah data master terlebih dahulu (`Menu`, `Pelanggan`, `Karyawan`).
2. Uji CRUD transaksi `Pesanan Dine-In` (`/pesanan-dine-in/...`) dan `Pesanan Takeaway` (`/pesanan-takeaway/...`), termasuk skenario error relasi tidak ditemukan (`400 Bad Request`).

### 5. Bahan Presentasi UAS
- Slide Presentasi: `Presentasi_UAS_Warkop_Nusantara.pptx`
- Panduan Demo & Tanya Jawab Kelompok: `PANDUAN_PRESENTASI_UAS.md`
- Visualisasi Interaktif Alur & Arsitektur 3D (`/arc`): `http://localhost:8080/arc/` (7 skenario alur end-to-end dengan kode asli & animasi 3D isometric)

## Daftar Endpoint Backend (Port `8090`)

| Modul | Endpoint |
| :--- | :--- |
| **Menu** | `GET /menu/getAll`, `GET /menu/getById/{id}`, `POST /menu/add`, `PUT /menu/update/{id}`, `DELETE /menu/deleteById/{id}` |
| **Pelanggan** | `GET /pelanggan/getAll`, `GET /pelanggan/getById/{id}`, `POST /pelanggan/add`, `PUT /pelanggan/update/{id}`, `DELETE /pelanggan/deleteById/{id}` |
| **Karyawan** | `GET /karyawan/getAll`, `GET /karyawan/getById/{id}`, `POST /karyawan/add`, `PUT /karyawan/update/{id}`, `DELETE /karyawan/deleteById/{id}` |
| **Pesanan Dine-In** | `GET /pesanan-dine-in/getAll`, `GET /pesanan-dine-in/getById/{id}`, `POST /pesanan-dine-in/add`, `PUT /pesanan-dine-in/update/{id}`, `PUT /pesanan-dine-in/bayar/{id}`, `DELETE /pesanan-dine-in/deleteById/{id}` |
| **Pesanan Takeaway** | `GET /pesanan-takeaway/getAll`, `GET /pesanan-takeaway/getById/{id}`, `POST /pesanan-takeaway/add`, `PUT /pesanan-takeaway/update/{id}`, `PUT /pesanan-takeaway/bayar/{id}`, `DELETE /pesanan-takeaway/deleteById/{id}` |
