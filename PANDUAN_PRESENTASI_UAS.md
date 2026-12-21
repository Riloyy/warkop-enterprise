# Panduan Presentasi, Demo & Tanya Jawab UAS — Warkop Nusantara (PG191)

**Anggota Kelompok:**
- **2311510420 — Agus** (Backend Data Master, Database MySQL, `seed.sql` & Postman Master)
- **2311510461 — Rilo** (Backend Transaksi Header–Detail, Modul Pembayaran, Postman Transaksi & 10 Unit Test Class)
- **2311510669 — Wildan** (Frontend Thymeleaf, Integrasi `RestTemplate`, Multi-Menu Cart, Pembayaran Multi-Metode, Struk 80mm, QRIS EMVCo & `/arc`)

---

## 1. Checklist Persiapan Sebelum Presentasi (10 Menit Sebelum Mulai)

1. **Pastikan MySQL aktif** (`127.0.0.1:3306`, `user: root`, `password: 210802`).
2. **Reset & isi ulang data contoh bersih** (opsional jika ingin mulai dari data rapi):
   ```bash
   mysql -h 127.0.0.1 -u root -p210802 db_warkop < seed.sql
   ```
   Hasil: `8 Menu`, `5 Pelanggan Member`, `4 Karyawan`, `5 Pesanan Dine-In (+ detail)`, `5 Pesanan Takeaway (+ detail)`, dan `6 Riwayat Pembayaran` (Total Omzet awal: **Rp 266.000**).
3. **Jalankan Backend (`warkop-backend`, Port `8090`)** di Terminal 1:
   ```bash
   mvn spring-boot:run
   ```
4. **Jalankan Frontend (`warkop-frontend`, Port `8080`)** di Terminal 2:
   ```bash
   cd warkop-frontend
   mvn spring-boot:run
   ```
5. **Siapkan 4 jendela di layar**:
   - Slide presentasi: `Presentasi_UAS_Warkop_Nusantara.pptx`
   - Browser Tab 1: `http://localhost:8080` (aplikasi utama) & Tab 2: `http://localhost:8080/arc/` (visualisasi interaktif Sequence & 3D Isometric — 9 skenario!)
   - Postman: import `warkop.postman_collection.json` (`baseUrl = http://localhost:8090`, 40 request)
   - IDE / Editor: buka 6 file alur kode end-to-end (daftar di Bagian 4).

---

## 2. Susunan Presentasi & Pembagian Giliran Bicara

| Bagian | Slide | Pembicara | Fokus yang Dijelaskan |
| :--- | :---: | :--- | :--- |
| Pembukaan, Gambaran Sistem & Pembagian Tugas | 1–3 | **Agus** | Tujuan Warkop Nusantara, pengguna sistem, arsitektur 2 service Spring Boot (`warkop-frontend:8080` ↔ `warkop-backend:8090`), peran masing-masing anggota |
| Rancangan Data (ERD) & Backend Master | 4–5 | **Agus** | 8 tabel `db_warkop` (3 Master, 2 Transaksi, 2 Detail, 1 Pembayaran), relasi `@ManyToOne`/`@OneToMany`, proteksi hapus FK (`DataIntegrityViolationException`) |
| Backend Transaksi, Pembayaran & Pengujian | 5, 9 | **Rilo** | 30 endpoint RESTful, validasi FK & stok multi-menu, nomor otomatis (`DI-`/`TA-`/`PAY-`), `GlobalExceptionHandler`, 40 request Postman & 10 Test Class (45 kasus uji) |
| Frontend Thymeleaf, Demo Live & Penjelasan Kode | 6–8, 10 | **Wildan** (+ kolaborasi demo) | Demo Dashboard & Master → Dine-In (Tunai) → Takeaway (Bayar Nanti) & Upgrade Member → QRIS/Struk/Riwayat Pembayaran/Postman, lalu telusuri 1 alur lengkap end-to-end (+ live `/arc`) |

---

## 3. Skrip Demo Live (Langkah demi Langkah — Selaras Slide 7)

### Tahap 1 — Dashboard & Data Master
1. Buka `http://localhost:8080`: tunjukkan kartu ringkasan jumlah data (8 Menu, 5 Pelanggan dengan rincian `5 Member · 0 Non-Member`, 4 Karyawan, 5 Dine-In, 5 Takeaway), grafik proporsi omzet Dine-In vs Takeaway (%), serta 6 transaksi terbaru teratas.
2. Buka **Pelanggan** (`/pelanggan/`):
   - Tunjukkan pemisahan 2 tab: **Pelanggan Member** dan **Pelanggan Non-Member (Pemesan Langsung)**.
   - Klik **Tambah Member** (`/pelanggan/add`) → tambah 1 Member baru → simpan → tunjukkan **Toast hijau**.
3. Buka **Menu** (`/menu/`):
   - **Uji Proteksi Hapus FK**: klik *Hapus* pada **ID 1 (`Kopi Hitam Tubruk`)** → konfirmasi di modal `#modalDelete` → tunjukkan **Toast merah**: *"Menu tidak dapat dihapus karena masih digunakan pada transaksi pesanan"*.
   - **Hapus Berhasil**: klik *Hapus* pada **ID 8 (`Susu Jahe Hangat`)** → konfirmasi di modal → berhasil terhapus (**Toast hijau**).

### Tahap 2 — Transaksi Dine-In (Multi-Menu & Bayar Tunai)
1. Klik menu **Dine-In** pada navbar (langsung membuka `/pesanan-dine-in/add`), isi **Nomor Meja** (mis. `Meja 07`).
2. Ketik nama pelanggan baru (mis. `Riko Baru` — otomatis muncul pratinjau *Pelanggan baru (Non-Member)*), pilih **Kasir/Karyawan** dari dropdown, lalu klik beberapa kartu menu di panel samping untuk menambahkan multi-menu ke keranjang (`+` / `−` / `Hapus`).
3. Klik **Buat Pesanan** → modal pembayaran muncul → pilih metode **Tunai**, masukkan uang diterima (atau pakai tombol cepat `Uang Pas` / `50.000`) & tunjukkan kalkulasi **kembalian otomatis**.
4. Klik **Bayar Tunai & Simpan** → transaksi tersimpan di baris teratas daftar dengan nomor otomatis `DI-ddMMyyyy-XXXX`, chip multi-menu, status **Lunas · Tunai**, dan tercatat otomatis di **Riwayat Pembayaran** (`/pembayaran/`).

### Tahap 3 — Transaksi Takeaway (Bayar Nanti), Upgrade Member & Hapus
1. Klik menu **Takeaway** pada navbar (`/pesanan-takeaway/add`), pilih **Metode Ambil** (`GoFood` / `Ambil Sendiri` / `GrabFood` / `ShopeeFood`).
2. Pilih pelanggan & kasir, tambahkan multi-menu di panel samping, lalu di modal pembayaran pilih **Bayar Nanti** → klik **Simpan (Belum Lunas)** → nomor `TA-ddMMyyyy-XXXX` tercatat berstatus **Belum Lunas**.
3. Buka `/pelanggan/` → pindah ke tab **Pelanggan Non-Member (Pemesan Langsung)** → klik **Jadikan Member** pada pelanggan Non-Member hasil Tahap 2 → lengkapi No. HP & alamat → simpan dan tunjukkan pelanggan berpindah ke tab **Pelanggan Member**.
4. Kembali ke daftar transaksi dan uji **Hapus** salah satu transaksi percobaan menggunakan Modal Konfirmasi Hapus (`#modalDelete`).

### Tahap 4 — Pelunasan QRIS/Transfer, Struk 80mm, Stok & Postman
1. Pada pesanan berstatus **Belum Lunas**, klik tombol **Bayar** → pilih metode **QRIS** (tunjukkan kode QR dinamis EMVCo sesuai nominal) atau **Transfer Bank** → klik **Konfirmasi Lunas**.
2. Klik **Struk** → tunjukkan struk termal **80mm** multi-menu berstatus **LUNAS** (siap cetak / Save as PDF).
3. Buka menu **Pembayaran** (`/pembayaran/`) → tunjukkan rekap total uang masuk per metode (**Tunai**, **QRIS**, **Transfer Bank**) beserta kode bukti `PAY-ddMMyyyy-XXXX` dan filter per metode.
4. Cek halaman **Menu** (`/menu/`) → tunjukkan stok berkurang saat pesanan dibuat dan kembali otomatis saat pesanan dihapus.
5. Buka **Postman** (`warkop.postman_collection.json`, 40 request):
   - Tunjukkan request CRUD sukses (`200 OK` dengan `ApiResponse` & `Status`), `PUT /pesanan-dine-in/bayar/{id}`.
   - Tunjukkan skenario error (`400 Bad Request`): relasi tidak ditemukan (`pelanggan.id = 999`), hapus master terpakai FK (`DELETE /menu/deleteById/1`), dan stok tidak mencukupi (`jumlah = 999`).

---

## 4. Penjelasan 1 Alur Kode Lengkap (End-to-End: Tambah Pesanan Dine-In)

Buka 6 file berikut secara berurutan (dapat didampingi visualisasi interaktif di `http://localhost:8080/arc/#/flows/pesan-dinein/1`):

1. **View Thymeleaf & JS** — `warkop-frontend/src/main/resources/templates/dinein/add.html` + `static/js/warkop.js`
   - Form `<form id="pesananForm" th:action="@{/pesanan-dine-in/add}" method="post" th:object="${pesanan}">`.
   - Kasir mengetik nama pelanggan (autocomplete `<datalist>` menampilkan label `[Member]`/`[Non-Member]`), memilih karyawan, dan mengeklik kartu menu di panel samping yang menyusun input hidden `cartItems` (JSON).
   - Saat submit, `warkop.js` menahan form (`preventDefault`) dan membuka modal pembayaran (`#modalQrisKonfirmasi`) untuk memilih **Tunai** (kembalian live), **QRIS** (payload EMVCo via `qris.js` + timer 5 menit), **Transfer Bank**, atau **Bayar Nanti**.

2. **Frontend Controller** — `warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananDineInController.java`
   - `showAddForm()` (`GET /pesanan-dine-in/add`) memuat data master lewat `loadMasterOptions(model)`.
   - `addPesananDineIn()` (`POST /pesanan-dine-in/add`) memanggil `PesananFormHelper.resolveOrCreatePelangganId(...)` (jika nama pelanggan belum ada, otomatis dibuat sebagai `NON_MEMBER`), mem-parse `cartItems` JSON menjadi `List<PesananDineInDetail>`, menetapkan `statusPembayaran` (`LUNAS` atau `BELUM_LUNAS`), `metodePembayaran`, dan `uangBayar`, lalu memanggil `pesananDineInProcess.savePesananDineIn(baru)` dan menyimpan pesan toast di `RedirectAttributes`.

3. **Frontend Process (`RestTemplate`)** — `warkop-frontend/src/main/java/com/warkop/frontend/process/PesananDineInProcess.java`
   - `savePesananDineIn()` membungkus objek header + `details` menjadi `HttpEntity<PesananDineIn>` JSON dan mengirim request `POST` ke `http://localhost:8090/pesanan-dine-in/add` via `restTemplate.exchange(...)`.
   - Jika backend mengembalikan HTTP 4xx/5xx, `BaseProcess.toServiceException()` membaca field `responseMessage` dari JSON agar pesan error tampil rapi di toast frontend.

4. **Backend REST Controller** — `src/main/java/com/warkop/controller/PesananDineInController.java`
   - `@PostMapping("/add")` menerima `@RequestBody PesananDineIn`, meneruskan ke `pesananDineInService.savePesananDineIn(pesanan)`.
   - Mengembalikan `ResponseEntity<Status>` dengan kode `200 OK` jika sukses, atau `400 Bad Request` beserta pesan `ServiceException` jika validasi gagal.

5. **Backend Service (Logika Bisnis)** — `src/main/java/com/warkop/service/PesananDineInService.java`
   - Anotasi `@Transactional(rollbackFor = ServiceException.class)` memastikan seluruh operasi (potong stok, simpan header+detail, catat pembayaran) bersifat atomik.
   - Memvalidasi field wajib & eksistensi FK (`Pelanggan`, `Karyawan`, serta setiap `Menu` di `details`), memeriksa kecukupan stok seluruh item, memotong stok otomatis, mengunci tanggal pesanan ke `LocalDate.now()`, membuat nomor unik `DI-ddMMyyyy-XXXX`, menghitung subtotal & `totalHarga` di server, serta menghitung kembalian Tunai.
   - Jika status `LUNAS`, otomatis memanggil `PembayaranService.catatPembayaranPesanan(...)` untuk membuat bukti `PAY-ddMMyyyy-XXXX` di tabel `pembayaran`.

6. **JPA Repository & Entity** — `src/main/java/com/warkop/entity/PesananDineIn.java` & `PesananDineInRepository.java`
   - Entity memetakan `@ManyToOne` (`pelanggan_id`, `karyawan_id`, `menu_id`) dan `@OneToMany(mappedBy = "pesananDineIn", cascade = CascadeType.ALL, orphanRemoval = true)` ke `pesanan_dine_in_detail`.
   - `pesananDineInRepository.save(pesanan)` menyimpan header beserta seluruh baris detail ke MySQL `db_warkop`, dan `PembayaranRepository.save(...)` menyimpan riwayat pembayaran Lunas.

---

## 5. Persiapan Tanya Jawab Dosen (FAQ)

1. **Apa bedanya `@Controller` di frontend dan `@RestController` di backend?**
   - `@Controller` di `warkop-frontend` mengembalikan **nama view HTML Thymeleaf** (mis. `"dinein/showAll"`) untuk dirender ke browser.
   - `@RestController` di `warkop-backend` adalah gabungan `@Controller + @ResponseBody`, sehingga langsung mengembalikan **data JSON** (`ApiResponse<T>` untuk GET, `Status` untuk POST/PUT/DELETE).

2. **Bagaimana cara frontend berkomunikasi dengan backend?**
   - Menggunakan bean `RestTemplate` (didefinisikan di `WarkopFrontendApplication`) pada layer `*Process` melalui `restTemplate.exchange(...)` dengan metode `GET`, `POST`, `PUT`, dan `DELETE` ke URL `warkop.backend.url=http://localhost:8090`.
   - Untuk response list generik (`ApiResponse<List<...>>`), dipakai `ParameterizedTypeReference` agar Jackson mengetahui tipe generiknya saat deserialisasi JSON.

3. **Kenapa `totalHarga` dan `kembalian` dihitung ulang di backend padahal di frontend sudah ada pratinjau live?**
   - Pratinjau di `warkop.js` hanya untuk UX kasir. Perhitungan resmi dilakukan di `PesananDineInService` / `PesananTakeawayService` memakai harga asli dari database (`menu.getHarga() * qty`) agar tidak bisa dimanipulasi dari sisi client/Postman.

4. **Bagaimana cara kerja relasi antar tabel di 8 tabel `db_warkop`?**
   - `PesananDineIn` dan `PesananTakeaway` memiliki `@ManyToOne` ke `Pelanggan`, `Karyawan`, dan `Menu`, serta `@OneToMany(cascade = CascadeType.ALL)` ke tabel detail (`pesanan_dine_in_detail` dan `pesanan_takeaway_detail`) untuk mendukung multi-menu dalam satu pesanan.
   - Tabel `pembayaran` merujuk transaksi secara polimorfik melalui kolom `jenis_pesanan` (`DINE_IN`/`TAKEAWAY`) dan `pesanan_id`, sehingga satu tabel riwayat pembayaran dapat mencatat kedua jenis transaksi sekaligus.

5. **Apa yang terjadi jika user mencoba menghapus Menu/Pelanggan/Karyawan yang sudah dipakai transaksi?**
   - MySQL menolak penghapusan karena constraint Foreign Key (`DataIntegrityViolationException`). Di `MenuService`, `PelangganService`, dan `KaryawanService`, exception tersebut ditangkap setelah `flush()` lalu diubah menjadi `ServiceException` (HTTP 400) dengan pesan ramah, bukan error `500 Internal Server Error`.

6. **Bagaimana mekanisme pemisahan Pelanggan Member dan Non-Member?**
   - Pelanggan yang didaftarkan melalui `/pelanggan/add` wajib memiliki No. HP aktif dan disimpan dengan `tipePelanggan = "MEMBER"`.
   - Nama pelanggan baru yang langsung diketik saat memesan di form Dine-In/Takeaway dibuat otomatis oleh `PesananFormHelper` dengan `tipePelanggan = "NON_MEMBER"` agar tidak mencemari daftar Member, dan sewaktu-waktu dapat di-upgrade lewat tombol **Jadikan Member** (`/pelanggan/update?id=...&promote=true`).

7. **Bagaimana jaminan konsistensi stok menu saat multi-menu dipesan, diubah, atau dihapus?**
   - Seluruh operasi `save`, `update`, dan `delete` di `PesananDineInService` dan `PesananTakeawayService` berjalan dalam `@Transactional(rollbackFor = ServiceException.class)`. Jika salah satu item di keranjang stoknya kurang, seluruh transaksi di-rollback sehingga stok item lain tidak ikut terpotong. Saat pesanan diubah atau dihapus, stok seluruh detail lama dikembalikan otomatis.

8. **Bagaimana cara kerja Modal Konfirmasi Hapus (`#modalDelete`) dan Notifikasi Toast?**
   - Tombol *Hapus* menyimpan atribut `data-item-id` dan `data-item-label`; saat modal Bootstrap dibuka (`show.bs.modal` di `warkop.js`), nilai dimasukkan ke form `POST /.../delete`.
   - Setelah proses selesai dan redirect, controller mengirim `toastMessage` dan `toastType` lewat `RedirectAttributes.addFlashAttribute(...)` yang otomatis ditampilkan oleh `bootstrap.Toast` pada `templates/fragments/layout.html`.

9. **Apakah payload QRIS disimpan di database?**
   - Tidak. Payload QRIS dibentuk dinamis di sisi browser oleh `static/js/qris.js` mengikuti standar **EMVCo TLV** (Merchant ID, mata uang `360` IDR, nominal tag `54`, nomor pesanan tag `62`, dan checksum **CRC-16/CCITT-FALSE** di tag `63`) lalu dirender menjadi SVG dengan `qrcode-generator`. Yang disimpan permanen di database MySQL adalah status pembayaran, metode bayar, uang bayar, kembalian, dan bukti pembayaran (`PAY-...`) di tabel `pembayaran`.

10. **Bagaimana cakupan pengujian otomatis (automated testing) di proyek ini?**
    - **Backend:** 10 test class / **45 kasus uji** (6 ControllerTest + 4 ServiceTest, termasuk `PembayaranControllerTest` & `PembayaranServiceTest`).
    - **Frontend:** 2 test class / **6 kasus uji** (`FrontendViewRenderTest` 5 uji yang memverifikasi HTTP 200 untuk seluruh **29 rute**, multi-menu cart, Member/Non-Member, Bayar Nanti & bayar Tunai + `WarkopFrontendApplicationTests`).
