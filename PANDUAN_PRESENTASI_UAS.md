# Panduan Presentasi, Demo & Tanya Jawab UAS — Warkop Nusantara (PG191)

**Anggota Kelompok:**
- **2311510420 — Agus** (Backend Data Master, Database MySQL & Postman Master)
- **2311510461 — Rilo** (Backend Transaksi, Validasi Relasi, Postman Transaksi & Unit Test)
- **2311510669 — Wildan** (Frontend Thymeleaf, Integrasi `RestTemplate`, Struk 80mm & QRIS)

---

## 1. Checklist Persiapan Sebelum Presentasi (10 Menit Sebelum Mulai)

1. **Pastikan MySQL aktif** (`127.0.0.1:3306`, kredensial diset melalui `.env` / environment variables sesuai `.env.example`).
2. **Reset & isi ulang data contoh bersih** (opsional jika ingin mulai dari data rapi):
   ```bash
   mysql -h 127.0.0.1 -u "$DB_USERNAME" -p db_warkop < seed.sql
   ```
   Hasil: `8 Menu`, `5 Pelanggan`, `4 Karyawan`, `5 Pesanan Dine-In`, `5 Pesanan Takeaway` (Total Omzet awal: **Rp 266.000**).
3. **Jalankan Backend (Port `8090`)** di Terminal 1:
   ```bash
   mvn spring-boot:run
   ```
4. **Jalankan Frontend (Port `8080`)** di Terminal 2:
   ```bash
   cd warkop-frontend
   mvn spring-boot:run
   ```
5. **Siapkan 4 jendela di layar**:
   - Slide presentasi: `Presentasi_UAS_Warkop_Nusantara.pptx`
   - Browser Tab 1: `http://localhost:8080` (aplikasi utama) & Tab 2: `http://localhost:8080/arc/` (visualisasi interaktif Sequence & 3D Isometric saat menjelaskan kode!)
   - Postman: import `warkop.postman_collection.json` (`baseUrl = http://localhost:8090`)
   - IDE / Editor: buka 6 file alur kode end-to-end (daftar di Bagian 4).

---

## 2. Susunan Presentasi & Pembagian Giliran Bicara

| Bagian | Slide | Pembicara | Fokus yang Dijelaskan |
| :--- | :---: | :--- | :--- |
| Pembukaan, Gambaran Sistem & Pembagian Tugas | 1–3 | **Agus** | Tujuan Warkop Nusantara, pengguna sistem, arsitektur 2 aplikasi Spring Boot (`8080` ↔ `8090`), peran masing-masing anggota |
| Rancangan Data (ERD) & Backend Master | 4–5 | **Agus** | 3 Master (`menu`, `pelanggan`, `karyawan`) + 2 Transaksi (`pesanan_dine_in`, `pesanan_takeaway`), relasi `@ManyToOne` |
| Backend Transaksi, Validasi & Pengujian Postman | 5, 9 | **Rilo** | Validasi FK, nomor pesanan otomatis (`DI-...`/`TA-...`), hitung `totalHarga` di server, `GlobalExceptionHandler`, Postman sukses & error 400 |
| Frontend Thymeleaf, Demo Live & Penjelasan Kode | 6–8, 10 | **Wildan** (+ kolaborasi demo) | Demo CRUD Master → Transaksi → Struk/QRIS, lalu telusuri 1 alur lengkap kode end-to-end |

---

## 3. Skrip Demo Live (Langkah demi Langkah)

### Tahap 1 — Dashboard & Data Master
1. Buka `http://localhost:8080`: tunjukkan kartu ringkasan jumlah data (8 Menu, 5 Pelanggan, 4 Karyawan, 5 Dine-In, 5 Takeaway) dan grafik persentase omzet Dine-In vs Takeaway.
2. Klik menu **Menu** (`/menu/`):
   - **Tambah**: klik *Tambah Menu* → isi mis. `Kopi Susu Butterscotch`, kategori `Kopi`, harga `18000`, stok `20` → simpan → tunjukkan **Toast hijau "Success"**.
   - **Detail & Ubah**: klik *Detail* lalu *Ubah* pada menu yang baru dibuat → ubah harga jadi `19000` → simpan.
   - **Uji Proteksi Hapus FK**: klik *Hapus* pada **ID 1 (`Kopi Hitam Tubruk`)** → klik konfirmasi di modal → tunjukkan **Toast merah**: *"Menu tidak dapat dihapus karena masih digunakan pada transaksi pesanan"*.
   - **Hapus Berhasil**: klik *Hapus* pada **ID 8 (`Susu Jahe Hangat`)** (atau menu baru tadi) → modal konfirmasi hapus muncul → klik *Hapus Menu* → berhasil terhapus.
3. Tunjukkan sekilas halaman **Pelanggan** (`/pelanggan/`) dan **Karyawan** (`/karyawan/`) bahwa CRUD + modal hapus + detail sudah lengkap.

### Tahap 2 — Transaksi Dine-In
1. Klik **Dine-In** (`/pesanan-dine-in/`) → klik **Catat Pesanan Dine-In**.
2. Isi Nomor Meja: `Meja 07`.
3. Pilih **Pelanggan**, **Karyawan**, dan **Menu** menggunakan input **`datalist`** (ketik ID atau pilih dari dropdown) → tunjukkan pratinjau nama muncul di bawah input dan **Nota Bon Kasir Live** di kanan langsung menghitung **Estimasi Total**.
4. Isi Jumlah Porsi: `2`, Catatan: `Sedikit gula` → klik **Simpan Pesanan**.
5. Tunjukkan baris baru di tabel: nomor pesanan otomatis (`DI-ddMMyyyy-XXXX`), nama pelanggan/menu/karyawan tampil dari objek relasi, dan total harga sesuai.

### Tahap 3 — Transaksi Takeaway, Ubah & Hapus
1. Klik **Takeaway** (`/pesanan-takeaway/`) → klik **Catat Pesanan Takeaway**.
2. Pilih Metode Ambil: `GoFood`, pilih relasi via `datalist`, isi jumlah `3` → klik **Simpan Pesanan** → nomor `TA-ddMMyyyy-XXXX` terbentuk otomatis.
3. Klik **Ubah** pada pesanan baru tersebut → ganti jumlah jadi `4` → simpan → tunjukkan `totalHarga` otomatis terhitung ulang oleh backend.
4. Klik **Hapus** pada pesanan percobaan → konfirmasi lewat modal → terhapus dengan toast notifikasi.

### Tahap 4 — Fitur Nilai Tambah (QRIS & Struk) + Postman
1. Di tabel Dine-In/Takeaway, klik tombol **QRIS** → modal QRIS EMVCo dinamis terbuka sesuai nomor pesanan & nominal → klik *Konfirmasi Lunas*.
2. Klik **Struk** → halaman struk termal 80mm terbuka (siap cetak / Save as PDF).
3. Buka **Postman** (`warkop.postman_collection.json`):
   - Jalankan `GET {{baseUrl}}/pesanan-dine-in/getAll` → tunjukkan JSON `ApiResponse` dengan `status.responseCode = 200` dan objek relasi lengkap.
   - Jalankan `POST Pesanan Dine-In - add (error, relasi tidak ditemukan)` (`pelanggan.id = 999`) → tunjukkan HTTP **400 Bad Request** dengan pesan `"Pelanggan dengan id 999 tidak ditemukan"`.

---

## 4. Penjelasan 1 Alur Kode Lengkap (End-to-End: Tambah Pesanan Dine-In)

Buka 6 file ini secara berurutan saat dosen meminta penjelasan kode:

1. **View Thymeleaf** — `warkop-frontend/src/main/resources/templates/dinein/add.html`
   - Form `<form th:action="@{/pesanan-dine-in/add}" method="post" th:object="${pesanan}">`
   - Pilihan data relasi menggunakan `<input list="datalistPelanggans" th:field="*{pelanggan.id}">` (sama untuk `karyawan.id` dan `menu.id`).
   - Script `static/js/warkop.js` (`syncOrderSlip()`) hanya menampilkan **estimasi live** di layar kasir.

2. **Frontend Controller** — `warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananDineInController.java`
   - `showAddForm()` (`GET /pesanan-dine-in/add`) memuat dropdown data master lewat `loadMasterOptions(model)`.
   - `addPesananDineIn()` (`POST /pesanan-dine-in/add`) menangkap `@ModelAttribute PesananDineIn`, memanggil `pesananDineInProcess.savePesananDineIn(pesanan)`, lalu mengirim pesan toast lewat `RedirectAttributes` dan redirect ke `/pesanan-dine-in/`.

3. **Frontend Process (`RestTemplate`)** — `warkop-frontend/src/main/java/com/warkop/frontend/process/PesananDineInProcess.java`
   - `savePesananDineIn()` mengirim request HTTP `POST` JSON ke `http://localhost:8090/pesanan-dine-in/add` via `restTemplate.exchange(url, HttpMethod.POST, entity, Status.class)`.
   - Jika backend mengembalikan HTTP 4xx/5xx, `BaseProcess.toServiceException()` membaca field `responseMessage` dari body JSON agar pesan error tampil rapi di toast frontend.

4. **Backend REST Controller** — `src/main/java/com/warkop/controller/PesananDineInController.java`
   - `@PostMapping("/add")` menerima `@RequestBody PesananDineIn`, meneruskan ke `pesananDineInService.savePesananDineIn(pesanan)`.
   - Mengembalikan `ResponseEntity<Status>` dengan kode `200 OK` jika sukses, atau `400 Bad Request` beserta pesan `ServiceException` jika validasi gagal.

5. **Backend Service (Logika Bisnis)** — `src/main/java/com/warkop/service/PesananDineInService.java`
   - `validateBasicFields()`: memastikan ID pelanggan/karyawan/menu tidak null, `nomorMeja` tidak kosong, dan `jumlah > 0`.
   - `attachValidatedRelations()`: mencari objek `Pelanggan`, `Karyawan`, dan `Menu` di database via repository masing-masing; jika tidak ada, melempar `ServiceException`.
   - Generate nomor transaksi unik: `"DI-" + ddMMyyyy + "-" + random(1000..9999)`.
   - Hitung total harga di server: `pesanan.getMenu().getHarga() * pesanan.getJumlah()`.

6. **JPA Repository & Entity** — `src/main/java/com/warkop/entity/PesananDineIn.java` & `PesananDineInRepository.java`
   - Entity memetakan `@ManyToOne` + `@JoinColumn(name = "pelanggan_id" / "karyawan_id" / "menu_id", nullable = false)`.
   - `pesananDineInRepository.save(pesanan)` menyimpan data ke tabel `pesanan_dine_in` di MySQL `db_warkop`.

---

## 5. Persiapan Tanya Jawab Dosen (FAQ)

1. **Apa bedanya `@Controller` di frontend dan `@RestController` di backend?**
   - `@Controller` di `warkop-frontend` mengembalikan **nama view HTML Thymeleaf** (mis. `"dinein/showAll"`) untuk dirender ke browser.
   - `@RestController` di backend adalah gabungan `@Controller + @ResponseBody`, sehingga langsung mengembalikan **data JSON** (`ApiResponse` / `Status`).

2. **Bagaimana cara frontend berkomunikasi dengan backend?**
   - Menggunakan bean `RestTemplate` (didefinisikan di `WarkopFrontendApplication`) pada class `*Process` melalui `restTemplate.exchange(...)` dengan metode `GET`, `POST`, `PUT`, dan `DELETE` ke URL `warkop.backend.url=http://localhost:8090`.
   - Untuk response list generik (`ApiResponse<List<...>>`), dipakai `ParameterizedTypeReference` agar Jackson tahu tipe generiknya saat deserialisasi JSON.

3. **Kenapa `totalHarga` dihitung ulang di backend padahal di frontend sudah ada pratinjau estimasi total?**
   - Pratinjau di `warkop.js` hanya untuk kenyamanan UX kasir. Perhitungan resmi dilakukan di `PesananDineInService` / `PesananTakeawayService` menggunakan harga asli dari database (`menu.getHarga() * jumlah`) agar tidak bisa dimanipulasi dari sisi client/Postman.

4. **Bagaimana cara kerja relasi antar tabel di JPA?**
   - Pada entity `PesananDineIn` dan `PesananTakeaway`, relasi ke 3 data master memakai anotasi `@ManyToOne` dan `@JoinColumn(name = "..._id", nullable = false)`. Artinya banyak transaksi dapat merujuk ke satu Menu, satu Pelanggan, dan satu Karyawan.

5. **Apa yang terjadi jika user mencoba menghapus Menu/Pelanggan/Karyawan yang sudah pernah dipakai di transaksi?**
   - Database menolak penghapusan karena constraint Foreign Key (`DataIntegrityViolationException`). Di `MenuService`, `PelangganService`, dan `KaryawanService`, exception tersebut ditangkap setelah `flush()` lalu diubah menjadi `ServiceException` (HTTP 400) dengan pesan yang ramah untuk user, bukan error `500 Internal Server Error`.

6. **Bagaimana cara kerja `datalist` pada form transaksi?**
   - Controller frontend mengirim daftar `pelanggans`, `karyawans`, dan `menus` ke model Thymeleaf. Tag `<datalist>` merender `<option th:value="${m.id}" th:label="...">`. Saat user memilih item, nilai ID masuk ke `th:field="*{menu.id}"` sehingga Spring MVC otomatis membentuk objek `pesanan.menu.id` untuk dikirim ke backend.

7. **Bagaimana cara kerja Modal Konfirmasi Hapus (`#modalDelete`)?**
   - Setiap tombol *Hapus* menyimpan atribut `data-item-id` dan `data-item-label`. Saat modal Bootstrap dibuka, event listener `show.bs.modal` di `static/js/warkop.js` membaca atribut tersebut dan memasukkannya ke input hidden `#deleteItemId` dan field readonly `#deleteItemLabel` di dalam form `POST /.../delete`.

8. **Bagaimana notifikasi sukses/gagal (Toast) bisa muncul setelah redirect?**
   - Controller frontend menyimpan `toastMessage` dan `toastType` ke `RedirectAttributes.addFlashAttribute(...)`. Setelah redirect, fragment `toast` di `templates/fragments/layout.html` menampilkannya, dan `warkop.js` otomatis menjalankan `new bootstrap.Toast(toastEl).show()`.

9. **Apa perbedaan `PesananDineIn` dan `PesananTakeaway`?**
   - Keduanya sama-sama memiliki relasi `@ManyToOne` ke `Pelanggan`, `Karyawan`, dan `Menu`, nomor pesanan otomatis, serta hitung total otomatis.
   - `PesananDineIn` mencatat `nomor_meja` dan memakai prefix nomor `DI-`, sedangkan `PesananTakeaway` mencatat `metode_ambil` (`Ambil Sendiri`, `GoFood`, `GrabFood`, `ShopeeFood`) dan memakai prefix nomor `TA-`.

10. **Bagaimana cara kerja QRIS di halaman struk & modal?**
    - Di `static/js/qris.js`, payload QRIS dibentuk mengikuti format EMVCo TLV (Merchant ID, kode mata uang `360` IDR, nominal tag `54`, nomor pesanan tag `62`, dan checksum **CRC-16/CCITT-FALSE** di tag `63`), lalu dirender menjadi SVG menggunakan library `qrcode-generator`.
