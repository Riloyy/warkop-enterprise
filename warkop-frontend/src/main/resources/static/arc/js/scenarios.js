export const STATE_KEYS = ['pesanan', 'stok', 'bayar', 'http'];

export const FLOWS = [
  {
    id: 'pesan-dinein',
    group: 'transaksi utama',
    title: 'Catat Pesanan Dine-In Multi-Menu (End-to-End)',
    summary: 'Alur lengkap dari form multi-menu + ketik nama pelanggan baru (auto Non-Member), konfirmasi QRIS 5 menit, RestTemplate POST, header–detail MySQL, sampai status langsung LUNAS.',
    initialState: { pesanan: '-', stok: '50 / 35', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'GET /pesanan-dine-in/add',
        node: 'frontend:PesananDineInController.showAddForm',
        line: 'loadMasterOptions(model);',
        text: 'Kasir membuka halaman tambah pesanan Dine-In. Frontend mengambil daftar Pelanggan (Member & Non-Member), Karyawan, dan Menu dari backend.',
        sees: 'Formulir Dine-In terbuka dengan autocomplete pelanggan [Member]/[Non-Member] + panel kartu menu multi-item di kanan.',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Pilih multi-menu -> Modal Bayar (Tunai/QRIS/Transfer/Bayar Nanti)',
        node: 'frontend:warkop.js',
        line: 'openQrisConfirm();',
        text: 'Kasir mengetik nama pelanggan baru, memilih beberapa kartu menu ke keranjang (cartItems JSON), lalu klik Buat Pesanan. Modal Pembayaran tampil dengan pilihan Tunai (hitung kembalian), QRIS (timer 5 menit), Transfer Bank, atau Bayar Nanti.',
        sees: 'Modal Pembayaran menampilkan 4 metode bayar lengkap dengan total gabungan seluruh menu.',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/add -> auto Non-Member & details',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'baru.setStatusPembayaran(STATUS_LUNAS);',
        text: 'Controller memeriksa nama pelanggan lewat PesananFormHelper (yang belum ada dibuat otomatis sebagai NON_MEMBER), mem-parse semua item cartItems ke List<PesananDineInDetail>, dan menandai status LUNAS.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'POST :8090/pesanan-dine-in/add (Header + Details JSON)',
        node: 'frontend:PesananDineInProcess.savePesananDineIn',
        line: 'HttpMethod.POST,',
        text: 'PesananDineInProcess membungkus header pesanan beserta daftar PesananDineInDetail menjadi JSON dan mengirim ke backend via RestTemplate.exchange().',
      },
      {
        from: 'backend', to: 'backend', kind: 'call',
        label: '@RestController terima @RequestBody PesananDineIn',
        node: 'backend:PesananDineInController.addPesananDineIn',
        line: 'pesananDineInService.savePesananDineIn(pesanan);',
        text: 'Backend PesananDineInController menerima payload header–detail JSON dan meneruskan eksekusi ke PesananDineInService.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Validasi FK & potong stok semua menu di details',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'menu.setStok(stokTersedia - qty);',
        state: { stok: '48 / 34' },
        text: 'Di dalam @Transactional, service memvalidasi Pelanggan & Karyawan lalu memotong stok setiap item menu di keranjang secara atomik.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'INSERT pesanan_dine_in + pesanan_dine_in_detail (LUNAS)',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'pesanan.setNomorPesanan("DI-"',
        state: { pesanan: 'DI-19122026-4821', bayar: 'LUNAS', http: '200 OK' },
        text: 'Service membuat nomor unik DI-ddMMyyyy-XXXX, menghitung subtotal tiap detail & totalHarga server-side, lalu menyimpan header + detail (CascadeType.ALL) dengan status LUNAS.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect:/pesanan-dine-in/ (terbaru di atas) + Toast',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'redirectAttributes.addFlashAttribute("toastType", "success");',
        sees: 'Transaksi baru langsung tampil paling atas di Daftar Transaksi & Dashboard dengan chip semua menu dan badge hijau "Lunas".',
        text: 'Daftar transaksi & Dashboard diurutkan dari ID terbaru sehingga transaksi baru selalu langsung terlihat di baris teratas.',
      },
    ],
  },
  {
    id: 'pesan-takeaway',
    group: 'transaksi utama',
    title: 'Catat Pesanan Takeaway Multi-Menu (GoFood / Bungkus)',
    summary: 'Transaksi ke-2: pesanan bungkus/ojek online dengan metodeAmbil, multi-menu PesananTakeawayDetail, prefix TA-..., potong stok per item, dan status LUNAS.',
    initialState: { pesanan: '-', stok: '35 / 60', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-takeaway/add (GoFood, multi-menu + QRIS)',
        node: 'frontend:takeaway/add.html',
        line: 'th:action="@{/pesanan-takeaway/add}"',
        text: 'Kasir memilih Metode Ambil "GoFood", mengetik nama pelanggan, menambahkan beberapa kartu menu di panel samping, lalu klik Berhasil di modal QRIS.',
        sees: 'Panel samping menghitung perkiraan total multi-menu secara live sebelum modal QRIS tampil.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'POST :8090/pesanan-takeaway/add (Header + Details)',
        node: 'frontend:PesananTakeawayProcess.savePesananTakeaway',
        line: 'String url = backendUrl + "/pesanan-takeaway/add";',
        text: 'PesananTakeawayProcess mengirim JSON pesanan beserta details & statusPembayaran LUNAS ke backend via RestTemplate POST.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Validasi FK & potong stok tiap item detail',
        node: 'backend:PesananTakeawayService.savePesananTakeaway',
        line: 'menu.setStok(stokTersedia - qty);',
        state: { stok: '32 / 58' },
        text: 'Backend memvalidasi Pelanggan & Karyawan lalu mengurangi stok seluruh menu di dalam details (mis. Indomie -3, Es Teh -2).',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'INSERT pesanan_takeaway + pesanan_takeaway_detail (LUNAS)',
        node: 'backend:PesananTakeawayService.savePesananTakeaway',
        line: 'pesanan.setNomorPesanan("TA-"',
        state: { pesanan: 'TA-19122026-7310', bayar: 'LUNAS', http: '200 OK' },
        text: 'Nomor pesanan otomatis TA-ddMMyyyy-XXXX dibuat, subtotal & totalHarga dihitung di server, dan header + detail tersimpan atomik.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect:/pesanan-takeaway/ (terbaru di atas) + Toast',
        node: 'frontend:PesananTakeawayController.addPesananTakeaway',
        line: 'return "redirect:/pesanan-takeaway/";',
        sees: 'Transaksi Takeaway baru dengan tag "GoFood", chip multi-menu, dan badge "Lunas" langsung tampil paling atas di daftar & Dashboard.',
        text: 'Browser diarahkan ke daftar Takeaway dengan notifikasi toast sukses.',
      },
    ],
  },
  {
    id: 'bayar-qris',
    group: 'transaksi utama',
    title: 'Pembayaran Multi-Metode (Tunai, QRIS, Transfer Bank)',
    summary: 'Kasir dapat melunasi pesanan saat checkout maupun dari Daftar/Struk menggunakan Tunai (hitung kembalian otomatis), QRIS dinamis EMVCo (CRC-16), Transfer Bank, atau Bayar Nanti.',
    initialState: { pesanan: 'DI-1003', stok: '40', bayar: 'BELUM_LUNAS', http: '-' },
    steps: [
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Pilih metode: Tunai (kembalian) / QRIS EMVCo / Transfer',
        node: 'frontend:qris.js',
        line: 'const selectExistingMethod = (method) =>',
        text: 'Pada modal pembayaran (#modalQris), kasir memilih metode Tunai (dengan nominal cepat & kalkulasi kembalian real-time), QRIS (SVG EMVCo + CRC-16), atau Transfer Bank (BCA/Mandiri).',
        sees: 'Modal Pembayaran terbuka menampilkan tab Tunai, QRIS, dan Transfer beserta total Rp 42.000.',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Checkout multi-metode (Tunai / QRIS 5 menit / Transfer / Bayar Nanti)',
        node: 'frontend:warkop.js',
        line: 'const selectCheckoutMethod = (method) =>',
        text: 'Pada form tambah pesanan, kasir juga bisa langsung melunasi via Tunai/QRIS/Transfer saat checkout atau memilih Bayar Nanti (status BELUM_LUNAS).',
        sees: 'Pembayaran Tunai otomatis menghitung kembalian dan menolak jika uang kurang; QRIS menjalankan timer 05:00.',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/bayar (id, metodePembayaran, uangBayar)',
        node: 'frontend:PesananDineInController.bayarPesananDineIn',
        line: 'pesananDineInProcess.bayarPesananDineIn(id, metodePembayaran, uangBayar)',
        text: 'Saat kasir klik Konfirmasi Lunas, form mengirim id, metodePembayaran (TUNAI/QRIS/TRANSFER), dan uangBayar ke frontend controller.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'PUT :8090/pesanan-dine-in/bayar/3 (PaymentRequest JSON)',
        node: 'frontend:PesananDineInProcess.bayarPesananDineIn',
        line: 'HttpMethod.PUT,',
        text: 'PesananDineInProcess mengirim payload JSON {metodePembayaran, uangBayar} ke endpoint REST PUT /pesanan-dine-in/bayar/3 via RestTemplate.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Validasi & UPDATE status=LUNAS + INSERT tabel pembayaran (PAY-...)',
        node: 'backend:PembayaranService.catatPembayaranPesanan',
        line: 'p.setKodePembayaran("PAY-"',
        state: { bayar: 'LUNAS · PAY-...', http: '200 OK' },
        text: 'Backend memvalidasi metode & kecukupan uang tunai, menghitung kembalian di server, lalu otomatis menyimpan bukti pembayaran berstempel waktu (PAY-ddMMyyyy-XXXX) ke tabel pembayaran di MySQL.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect + tampil di Riwayat Pembayaran (/pembayaran/) & Struk',
        node: 'frontend:PembayaranController.getAllPembayaran',
        line: 'pembayaranProcess.getAllPembayaran()',
        sees: 'Bukti pembayaran (PAY-...) langsung muncul di menu Riwayat Pembayaran (/pembayaran/) lengkap dengan rekap Tunai/QRIS/Transfer, uang bayar, dan kembalian.',
        text: 'Kasir dapat memantau seluruh pemasukan per metode di halaman Riwayat Pembayaran dan mencetak Struk 80mm.',
      },
    ],
  },
  {
    id: 'pelanggan-member',
    group: 'master & pelanggan',
    title: 'Pemisahan Pelanggan Member vs Non-Member & Upgrade',
    summary: 'Pelanggan yang diketik langsung saat memesan tercatat terpisah sebagai NON_MEMBER, sedangkan pendaftaran di /pelanggan/add menjadi MEMBER dan Non-Member bisa di-upgrade lewat "Jadikan Member".',
    initialState: { pesanan: 'Non-Member', stok: '-', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'Ketik nama baru saat pesan -> otomatis NON_MEMBER',
        node: 'frontend:PesananFormHelper.resolveOrCreatePelangganId',
        line: 'baru.setTipePelanggan(Pelanggan.TIPE_NON_MEMBER);',
        text: 'Saat kasir mengetik nama pelanggan yang belum ada di form Dine-In/Takeaway, PesananFormHelper membuat pelanggan otomatis dengan tipePelanggan = NON_MEMBER agar tidak tercampur dengan daftar Member.',
        sees: 'Di bawah input muncul preview: Pelanggan baru (Non-Member): "Riko".',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'GET /pelanggan/ -> pisah 2 Tab (Member & Non-Member)',
        node: 'frontend:PelangganController.getAllPelanggan',
        line: 'pelanggans',
        text: 'PelangganController memisahkan data menjadi pelangganMembers dan pelangganNonMembers untuk ditampilkan pada dua tab terpisah di pelanggan/showAll.html.',
        sees: 'Halaman Pelanggan menampilkan Tab "Pelanggan Member" dan Tab "Pelanggan Non-Member (Pemesan Langsung)" beserta tombol "Jadikan Member".',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'GET /pelanggan/update?id=6&promote=true (Jadikan Member)',
        node: 'frontend:PelangganController.showEditForm',
        line: 'if (promote)',
        text: 'Saat kasir klik "Jadikan Member" pada baris Non-Member, form edit terbuka dengan mode upgrade: status otomatis diset MEMBER dan placeholder "-" dikosongkan untuk diisi No. HP & alamat.',
        sees: 'Form "Jadikan Pelanggan Member" meminta No. HP aktif dan alamat lengkap.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'PUT :8090/pelanggan/update/6 (tipePelanggan = MEMBER)',
        node: 'frontend:PelangganProcess.updatePelanggan',
        line: 'HttpMethod.PUT,',
        text: 'Frontend mengirim perubahan data pelanggan ke backend via RestTemplate PUT.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Validasi No. HP Member & UPDATE pelanggan.tipe_pelanggan',
        node: 'backend:PelangganService.validate',
        line: 'if (TIPE_MEMBER.equals(pelanggan.getTipePelanggan()))',
        state: { pesanan: 'MEMBER', http: '200 OK' },
        text: 'PelangganService memastikan No. HP Member aktif (bukan "-") lalu menyimpan status MEMBER ke tabel pelanggan di MySQL.',
        sees: 'Pelanggan berpindah ke Tab "Pelanggan Member", berlabel [Member] di autocomplete pesanan, dan hitungan Member di Dashboard bertambah.',
      },
    ],
  },
  {
    id: 'qris-expired',
    group: 'validasi & error',
    title: 'Pembayaran QRIS Kedaluwarsa (Timer 5 Menit Habis)',
    summary: 'Jika pelanggan tidak menyelesaikan pembayaran QRIS dalam 5 menit (05:00 -> 00:00), tombol Berhasil otomatis dinonaktifkan sehingga pesanan tidak tersimpan dan stok tetap utuh.',
    breaks: 'warkop.js renderCountdown() -> remainingSeconds <= 0 (00:00)',
    recovery: 'Kasir klik "Ubah" (data form & cart tetap utuh untuk buat QRIS baru) atau "Batal" (form & cart dikosongkan).',
    initialState: { pesanan: 'DRAFT', stok: '50 (utuh)', bayar: '05:00', http: 'BELUM POST' },
    steps: [
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Klik Buat Pesanan -> preventDefault() & buka Modal QRIS',
        node: 'frontend:warkop.js',
        line: 'if (!confirmModalEl || confirmed) return;',
        text: 'Saat kasir menekan "Buat Pesanan", submit form ditahan di browser (belum mengirim POST ke server) dan modal konfirmasi QRIS dibuka terlebih dahulu.',
        sees: 'Modal QRIS terbuka menampilkan kode QR dinamis draft, daftar menu, dan total pembayaran.',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Timer hitung mundur berjalan 05:00 -> 00:01',
        node: 'frontend:warkop.js',
        line: 'remainingSeconds = 300;',
        state: { bayar: '00:01' },
        text: 'startCountdown() menyalakan interval 1 detik yang terus mengurangi remainingSeconds dari 300 detik hingga habis sambil menunggu pelanggan memindai QRIS.',
        sees: 'Angka "Sisa waktu bayar" di modal terus berkurang setiap detik.',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui', outcome: 'fail',
        label: 'Timer habis (00:00) -> tombol Berhasil disabled & alert merah',
        node: 'frontend:warkop.js',
        line: 'okBtn.disabled = expired;',
        state: { pesanan: 'EXPIRED', bayar: '00:00 (EXPIRED)', http: 'TIDAK DIKIRIM' },
        text: 'Begitu remainingSeconds <= 0, interval dihentikan, tombol "Berhasil" dinonaktifkan (disabled = true), dan peringatan merah kedaluwarsa ditampilkan. Tidak ada data yang ditulis ke backend maupun MySQL.',
        sees: 'Tombol "Berhasil" tidak bisa diklik, muncul teks merah: "QRIS kedaluwarsa. Klik Ubah untuk memperbarui pesanan."',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Opsi 1: Klik "Ubah" -> kembali ke form (data & cart tetap utuh)',
        node: 'frontend:warkop.js',
        line: "document.getElementById('qrisUbahBtn')",
        state: { pesanan: 'DRAFT', bayar: 'SIAP ULANG' },
        text: 'Jika pelanggan masih jadi memesan, kasir klik "Ubah": modal ditutup tanpa menghapus isi form/keranjang. Kasir cukup klik "Buat Pesanan" lagi untuk menerbitkan QRIS & timer 05:00 baru.',
        sees: 'Kembali ke formulir dengan nama pelanggan, meja/metode, dan keranjang menu masih lengkap.',
      },
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Opsi 2: Klik "Batal" -> reset form & kosongkan keranjang',
        node: 'frontend:warkop.js',
        line: "document.getElementById('qrisBatalBtn')",
        state: { pesanan: 'DIBATALKAN', stok: '50 (utuh)', bayar: '-', http: 'NO REQUEST' },
        text: 'Jika pelanggan membatalkan pesanan, kasir klik "Batal": modal ditutup, form.reset() dijalankan, cart.clear() mengosongkan keranjang, dan stok database tidak pernah berkurang.',
        sees: 'Form kembali kosong bersih, siap melayani pelanggan berikutnya.',
      },
    ],
  },
  {
    id: 'stok-kurang',
    group: 'validasi & error',
    title: 'Pesanan Ditolak: Stok Menu Tidak Mencukupi',
    summary: 'Skenario gagal: salah satu menu di keranjang melebihi stok tersedia ditolak otomatis oleh ServiceException dengan rollback @Transactional.',
    breaks: 'PesananDineInService.savePesananDineIn (stokTersedia < qty)',
    recovery: 'HTTP 400 Bad Request -> toast merah di frontend, stok semua menu & tabel tetap aman.',
    initialState: { pesanan: '-', stok: '50', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/add (qty = 999)',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'pesananDineInProcess.savePesananDineIn(baru);',
        text: 'Kasir (atau pengujian) mencoba memesan 999 porsi Kopi Hitam Tubruk padahal stok hanya 50.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'POST :8090/pesanan-dine-in/add',
        node: 'frontend:PesananDineInProcess.savePesananDineIn',
        line: 'HttpMethod.POST,',
        text: 'Frontend meneruskan payload ke backend REST API via RestTemplate.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'SELECT menu BY id -> stok = 50',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'menuRepository.findById(menuId)',
        text: 'Service membaca stok aktual tiap menu dalam detail pesanan dari database MySQL (50 porsi).',
      },
      {
        from: 'backend', to: 'backend', kind: 'call', outcome: 'fail',
        label: 'throw ServiceException (stok 50 < 999)',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'if (stokTersedia < qty)',
        state: { http: '400 BAD_REQUEST' },
        text: 'Validasi stok gagal! Service melempar ServiceException sehingga @Transactional melakukan rollback dan tidak ada INSERT/UPDATE ke database.',
      },
      {
        from: 'backend', to: 'frontend', kind: 'http', outcome: 'fail',
        label: '400 Bad Request {responseMessage}',
        node: 'frontend:BaseProcess.toServiceException',
        line: 'if (root.hasNonNull("responseMessage"))',
        text: 'BaseProcess menangkap HttpClientErrorException 400 dan mengekstrak pesan ramah "Stok menu Kopi Hitam Tubruk tidak mencukupi (tersisa 50)".',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route', outcome: 'fail',
        label: '302 redirect + Toast Gagal (Merah)',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'redirectAttributes.addFlashAttribute("toastType", "failed");',
        sees: 'Toast merah muncul menjelaskan sisa stok tersedia. Stok di database tetap utuh 50.',
        text: 'User langsung mengetahui penyebab kegagalan tanpa melihat halaman Whitelabel Error 500.',
      },
    ],
  },
  {
    id: 'hapus-master-fk',
    group: 'validasi & error',
    title: 'Proteksi Hapus Master Masih Dipakai Transaksi',
    summary: 'Menghapus Menu ID 1 yang masih dirujuk oleh pesanan ditolak dengan pesan rapi melalui DataIntegrityViolationException.',
    breaks: 'MySQL Foreign Key constraint pada pesanan_dine_in / pesanan_dine_in_detail',
    recovery: 'MenuService mengubah exception FK menjadi HTTP 400 dengan pesan ramah.',
    initialState: { pesanan: 'DI-1001 (menu=1)', stok: '50', bayar: 'LUNAS', http: '-' },
    steps: [
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Klik Hapus Menu ID 1 -> Modal #modalDelete',
        node: 'frontend:warkop.js',
        line: "modalDelete.addEventListener('show.bs.modal'",
        text: 'JavaScript membaca data-item-id="1" dan mengisi input modal konfirmasi hapus sebelum form dikirim.',
        sees: 'Modal konfirmasi muncul bertuliskan "Yakin ingin menghapus menu Kopi Hitam Tubruk?"',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /menu/delete (id = 1)',
        node: 'frontend:MenuController.deleteMenu',
        line: 'menuProcess.deleteMenuById(menu.getId());',
        text: 'Form modal mengirim POST /menu/delete ke frontend MenuController.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'DELETE :8090/menu/deleteById/1',
        node: 'frontend:MenuProcess.deleteMenuById',
        line: 'HttpMethod.DELETE,',
        text: 'MenuProcess memanggil backend dengan RestTemplate HTTP DELETE.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db', outcome: 'fail',
        label: 'DELETE FROM menu WHERE id=1 -> FK Violation!',
        node: 'backend:MenuService.deleteMenuById',
        line: 'catch (DataIntegrityViolationException e)',
        state: { http: '400 BAD_REQUEST' },
        text: 'MySQL menolak penghapusan karena ID 1 dipakai oleh transaksi pesanan. MenuService menangkap DataIntegrityViolationException dan mengubahnya menjadi ServiceException (400).',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route', outcome: 'fail',
        label: 'Toast Gagal: masih digunakan pada transaksi',
        node: 'frontend:MenuController.deleteMenu',
        line: 'redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());',
        sees: 'Toast merah: "Menu tidak dapat dihapus karena masih digunakan pada transaksi pesanan."',
        text: 'Integritas data terjaga; untuk hapus berhasil saat demo, gunakan Menu ID 8 (Susu Jahe Hangat).',
      },
    ],
  },
  {
    id: 'hapus-pesanan-stok',
    group: 'validasi & error',
    title: 'Hapus Transaksi & Kembalikan Stok Semua Item',
    summary: 'Saat transaksi pesanan dihapus melalui modal konfirmasi, backend otomatis mengembalikan stok seluruh menu pada detail transaksi terkait.',
    initialState: { pesanan: 'DI-1005 (qty=4)', stok: '60', bayar: 'LUNAS', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/delete (id = 5)',
        node: 'frontend:PesananDineInController.deletePesananDineIn',
        line: 'pesananDineInProcess.deletePesananDineInById(pesanan.getId());',
        text: 'Kasir mengonfirmasi penghapusan transaksi DI-18122026-1005 lewat modal konfirmasi hapus pada daftar transaksi.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'DELETE :8090/pesanan-dine-in/deleteById/5',
        node: 'frontend:PesananDineInProcess.deletePesananDineInById',
        line: 'HttpMethod.DELETE,',
        text: 'Frontend mengirim request DELETE ke backend port 8090 via RestTemplate.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'UPDATE menu SET stok = stok + qty (semua detail)',
        node: 'backend:PesananDineInService.deletePesananDineInById',
        line: 'for (PesananDineInDetail detail : existing.getDetails())',
        state: { stok: '64 (+4)' },
        text: 'Sebelum transaksi dihapus, service menelusuri seluruh detail item (atau fallback header legacy) dan mengembalikan stok setiap menu terkait.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'DELETE pesanan_dine_in & cascade pesanan_dine_in_detail',
        node: 'backend:PesananDineInService.deletePesananDineInById',
        line: 'pesananDineInRepository.deleteById(id);',
        state: { pesanan: 'DELETED', http: '200 OK' },
        text: 'Header transaksi beserta detailnya terhapus atomik dan respons 200 OK dikirim kembali ke frontend.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect + Toast Sukses',
        node: 'frontend:PesananDineInController.deletePesananDineIn',
        line: 'redirectAttributes.addFlashAttribute("toastType", "success");',
        sees: 'Baris DI-1005 hilang dari tabel, dan stok menu di halaman Menu otomatis bertambah kembali.',
        text: 'Penghapusan selesai secara atomik di dalam satu transaksi Spring.',
      },
    ],
  },
  {
    id: 'postman-api',
    group: 'master & postman',
    title: 'Uji Langsung REST API via Postman (40 Request)',
    summary: 'Pengujian backend REST API secara langsung tanpa frontend menggunakan warkop.postman_collection.json (header–detail, Member/Non-Member, sukses 200 & error 400).',
    initialState: { pesanan: 'DI-1001..5', stok: '50', bayar: 'MIXED', http: '-' },
    steps: [
      {
        from: 'postman', to: 'backend', kind: 'http',
        label: 'GET :8090/pesanan-dine-in/getAll',
        node: 'backend:PesananDineInController.getAllPesananDineIn',
        line: 'response.setData(pesananDineInService.getAllPesananDineIn());',
        text: 'Postman memanggil langsung backend REST API untuk membaca semua transaksi Dine-In terurut dari terbaru beserta list details.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'SELECT pesanan_dine_in + details (terurut ID DESC)',
        node: 'backend:PesananDineInService.getAllPesananDineIn',
        line: 'pesananDineInRepository.findAll()',
        state: { http: '200 OK' },
        text: 'Hibernate mengambil seluruh transaksi beserta relasi Pelanggan (termasuk tipePelanggan), Karyawan, Menu, dan details.',
      },
      {
        from: 'backend', to: 'postman', kind: 'http',
        label: '200 OK  ApiResponse {status, data: [...]}',
        node: 'backend:ApiResponse',
        line: 'public class ApiResponse',
        sees: 'JSON bersih dengan status.responseCode = 200 dan list data transaksi lengkap beserta array details.',
        text: 'Format respon konsisten di seluruh 5 modul Master & Transaksi.',
      },
      {
        from: 'postman', to: 'backend', kind: 'http', outcome: 'fail',
        label: 'POST /pesanan-dine-in/add (pelanggan.id = 999)',
        node: 'backend:PesananDineInService.attachValidatedRelations',
        line: '"Pelanggan dengan id "',
        state: { http: '400 BAD_REQUEST' },
        text: 'Skenario negatif di Postman: mengirim ID pelanggan yang tidak ada ditolak dengan HTTP 400 dan pesan "Pelanggan dengan id 999 tidak ditemukan".',
        sees: 'Postman menerima status 400 Bad Request dengan JSON Status konsisten.',
      },
    ],
  },
];

export function lanesOf(flow) {
  const order = ['browser', 'postman', 'frontend', 'backend', 'mysql'];
  const used = new Set();
  for (const s of flow.steps) {
    used.add(s.from);
    used.add(s.to);
  }
  return order.filter((l) => used.has(l));
}

export function stateAt(flow, step) {
  const cur = { ...(flow.initialState || {}) };
  for (let i = 0; i <= step && i < flow.steps.length; i++) {
    if (flow.steps[i].state) Object.assign(cur, flow.steps[i].state);
  }
  return cur;
}

export function findNeedleRow(node, text, needle) {
  if (!text) return node?.row ?? 0;
  const lines = text.split('\n');
  const start = node?.row ?? 0;
  const end = node?.endRow ?? (lines.length - 1);
  if (needle) {
    for (let i = start; i <= Math.min(end, lines.length - 1); i++) {
      if (lines[i].includes(needle)) return i;
    }
    for (let i = 0; i < lines.length; i++) {
      if (lines[i].includes(needle)) return i;
    }
  }
  return start;
}
