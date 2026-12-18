export const STATE_KEYS = ['pesanan', 'stok', 'bayar', 'http'];

export const FLOWS = [
  {
    id: 'pesan-dinein',
    group: 'transaksi utama',
    title: 'Catat Pesanan Dine-In (End-to-End)',
    summary: 'Alur lengkap dari form Thymeleaf (datalist), RestTemplate POST, validasi 3 FK + potong stok otomatis, sampai tersimpan di MySQL db_warkop.',
    initialState: { pesanan: '-', stok: '50', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'GET /pesanan-dine-in/add',
        node: 'frontend:PesananDineInController.showAddForm',
        line: 'loadMasterOptions(model);',
        text: 'Kasir membuka halaman tambah pesanan Dine-In. Frontend mengambil daftar Pelanggan, Karyawan, dan Menu dari backend untuk mengisi pilihan datalist.',
        sees: 'Formulir Pesanan Dine-In terbuka dengan pilihan datalist + Nota Bon Kasir live di kanan.',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/add (datalist IDs)',
        node: 'frontend:dinein/add.html',
        line: 'th:action="@{/pesanan-dine-in/add}"',
        text: 'Kasir memilih pelanggan.id, karyawan.id, menu.id lewat <datalist>, mengisi Meja 01 dan jumlah = 2, lalu klik Simpan Pesanan.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'POST :8090/pesanan-dine-in/add (JSON)',
        node: 'frontend:PesananDineInProcess.savePesananDineIn',
        line: 'HttpMethod.POST,',
        text: 'PesananDineInProcess membungkus model menjadi JSON (application/json) dan memanggil backend menggunakan RestTemplate.exchange().',
      },
      {
        from: 'backend', to: 'backend', kind: 'call',
        label: '@RestController terima @RequestBody',
        node: 'backend:PesananDineInController.addPesananDineIn',
        line: 'pesananDineInService.savePesananDineIn(pesanan);',
        text: 'Backend PesananDineInController menerima payload JSON dan meneruskan eksekusi ke PesananDineInService.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'SELECT pelanggan, karyawan, menu BY id',
        node: 'backend:PesananDineInService.attachValidatedRelations',
        line: 'menuRepository.findById(',
        text: 'Service memvalidasi eksistensi ketiga data master (Pelanggan, Karyawan, Menu) di MySQL agar tidak ada relasi Foreign Key palsu.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Cek stok >= 2 & UPDATE menu.stok = 48',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'menu.setStok(stokTersedia - pesanan.getJumlah());',
        state: { stok: '48 (-2)' },
        text: 'Di dalam @Transactional, service memastikan stok mencukupi lalu otomatis memotong stok menu dan menyimpannya ke tabel menu.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'INSERT pesanan_dine_in (DI-..., total, BELUM_LUNAS)',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'pesanan.setNomorPesanan("DI-"',
        state: { pesanan: 'DI-18122026-4821', bayar: 'BELUM_LUNAS', http: '200 OK' },
        text: 'Service membuat nomor transaksi unik DI-ddMMyyyy-XXXX, menghitung totalHarga = harga x jumlah di server, set BELUM_LUNAS, lalu INSERT ke db_warkop.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect:/pesanan-dine-in/ + Toast',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'redirectAttributes.addFlashAttribute("toastType", "success");',
        sees: 'Tabel Dine-In menampilkan transaksi baru dengan badge "Belum Lunas" dan toast hijau "Success".',
        text: 'Controller frontend menyisipkan flash attribute toast sukses dan mengarahkan browser kembali ke daftar transaksi.',
      },
    ],
  },
  {
    id: 'pesan-takeaway',
    group: 'transaksi utama',
    title: 'Catat Pesanan Takeaway (GoFood / Bungkus)',
    summary: 'Transaksi ke-2: pesanan bungkus/ojek online dengan metodeAmbil, prefix nomor TA-..., validasi 3 FK, dan potong stok otomatis.',
    initialState: { pesanan: '-', stok: '35', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-takeaway/add (GoFood, qty 3)',
        node: 'frontend:takeaway/add.html',
        line: 'th:action="@{/pesanan-takeaway/add}"',
        text: 'Kasir memilih Metode Ambil "GoFood", memilih Pelanggan/Karyawan/Menu via datalist, mengisi jumlah 3 porsi, dan klik Simpan.',
        sees: 'Live Nota Takeaway langsung menampilkan estimasi total Rp 42.000 sebelum disimpan.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'POST :8090/pesanan-takeaway/add',
        node: 'frontend:PesananTakeawayProcess.savePesananTakeaway',
        line: 'String url = backendUrl + "/pesanan-takeaway/add";',
        text: 'PesananTakeawayProcess mengirim JSON pesanan ke backend via RestTemplate POST.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'Validasi 3 FK & potong stok Indomie (-3)',
        node: 'backend:PesananTakeawayService.savePesananTakeaway',
        line: 'menu.setStok(stokTersedia - pesanan.getJumlah());',
        state: { stok: '32 (-3)' },
        text: 'Backend memvalidasi Pelanggan, Karyawan, dan Menu lalu mengurangi stok Indomie Goreng dari 35 menjadi 32.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'INSERT pesanan_takeaway (TA-..., Rp 42.000)',
        node: 'backend:PesananTakeawayService.savePesananTakeaway',
        line: 'pesanan.setNomorPesanan("TA-"',
        state: { pesanan: 'TA-18122026-7310', bayar: 'BELUM_LUNAS', http: '200 OK' },
        text: 'Nomor pesanan otomatis dengan prefix TA- dibuat dan total harga dihitung resmi oleh server.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect:/pesanan-takeaway/ + Toast',
        node: 'frontend:PesananTakeawayController.addPesananTakeaway',
        line: 'return "redirect:/pesanan-takeaway/";',
        sees: 'Baris baru dengan tag "GoFood" dan nomor TA-... langsung muncul di daftar Takeaway.',
        text: 'Browser diarahkan ke daftar Takeaway dengan notifikasi toast sukses.',
      },
    ],
  },
  {
    id: 'bayar-qris',
    group: 'transaksi utama',
    title: 'Pembayaran QRIS & Konfirmasi Lunas Permanen',
    summary: 'Kasir menampilkan kode QRIS dinamis berstandar EMVCo (CRC-16), lalu menyimpan status LUNAS secara permanen ke MySQL lewat PUT /bayar/{id}.',
    initialState: { pesanan: 'DI-1003', stok: '40', bayar: 'BELUM_LUNAS', http: '-' },
    steps: [
      {
        from: 'browser', to: 'browser', kind: 'ui',
        label: 'Klik QRIS -> render payload EMVCo + CRC-16',
        node: 'frontend:qris.js',
        line: 'buildQrisPayload(orderNumber, amount)',
        text: 'Saat tombol QRIS diklik, qris.js membentuk string QRIS EMVCo TLV lengkap dengan nominal pesanan (tag 54) dan checksum CRC-16/CCITT-FALSE, lalu merendernya menjadi SVG.',
        sees: 'Modal QRIS terbuka menampilkan kode QR dinamis Warkop Nusantara dan nominal Rp 42.000.',
      },
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/bayar (id=3)',
        node: 'frontend:PesananDineInController.bayarPesananDineIn',
        line: 'pesananDineInProcess.bayarPesananDineIn(id);',
        text: 'Setelah pelanggan selesai scan dan bayar, kasir menekan tombol "Konfirmasi Lunas" yang mengirim form POST ke frontend controller.',
      },
      {
        from: 'frontend', to: 'backend', kind: 'http',
        label: 'PUT :8090/pesanan-dine-in/bayar/3',
        node: 'frontend:PesananDineInProcess.bayarPesananDineIn',
        line: 'HttpMethod.PUT,',
        text: 'PesananDineInProcess memanggil endpoint REST PUT /pesanan-dine-in/bayar/3 via RestTemplate.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'UPDATE pesanan_dine_in SET status_pembayaran = LUNAS',
        node: 'backend:PesananDineInService.bayarPesananDineIn',
        line: 'existing.setStatusPembayaran(STATUS_LUNAS);',
        state: { bayar: 'LUNAS', http: '200 OK' },
        text: 'Backend memperbarui kolom status_pembayaran menjadi LUNAS dan menyimpannya ke database MySQL db_warkop.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect + badge hijau "Lunas"',
        node: 'frontend:PesananDineInController.bayarPesananDineIn',
        line: 'return "redirect:" + target;',
        sees: 'Badge berubah jadi "Lunas" permanen (tetap Lunas meski di-refresh) dan Struk 80mm menampilkan LUNAS (QRIS).',
        text: 'Kasir kembali ke daftar/struk dengan toast konfirmasi pembayaran Lunas.',
      },
    ],
  },
  {
    id: 'stok-kurang',
    group: 'validasi & error',
    title: 'Pesanan Ditolak: Stok Menu Tidak Mencukupi',
    summary: 'Skenario gagal: pesanan melebihi stok tersedia ditolak otomatis oleh ServiceException sebelum data ditulis ke MySQL.',
    breaks: 'PesananDineInService.savePesananDineIn (stokTersedia < jumlah)',
    recovery: 'HTTP 400 Bad Request -> toast merah di frontend, stok & tabel tetap aman.',
    initialState: { pesanan: '-', stok: '50', bayar: '-', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/add (jumlah = 999)',
        node: 'frontend:PesananDineInController.addPesananDineIn',
        line: 'pesananDineInProcess.savePesananDineIn(pesanan);',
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
        node: 'backend:PesananDineInService.attachValidatedRelations',
        line: 'menuRepository.findById(',
        text: 'Service membaca stok aktual Kopi Hitam Tubruk dari database MySQL (50 porsi).',
      },
      {
        from: 'backend', to: 'backend', kind: 'call', outcome: 'fail',
        label: 'throw ServiceException (stok 50 < 999)',
        node: 'backend:PesananDineInService.savePesananDineIn',
        line: 'if (stokTersedia < pesanan.getJumlah())',
        state: { http: '400 BAD_REQUEST' },
        text: 'Validasi stok gagal! Service melempar ServiceException sehingga transaksi dibatalkan dan tidak ada INSERT/UPDATE ke database.',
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
    breaks: 'MySQL Foreign Key constraint pada pesanan_dine_in.menu_id',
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
        text: 'MySQL menolak penghapusan karena ID 1 dipakai oleh pesanan_dine_in. MenuService menangkap DataIntegrityViolationException dan mengubahnya menjadi ServiceException (400).',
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
    title: 'Hapus Transaksi & Kembalikan Stok Otomatis',
    summary: 'Saat transaksi pesanan dihapus melalui modal konfirmasi, backend otomatis mengembalikan jumlah porsi ke stok menu terkait.',
    initialState: { pesanan: 'DI-1005 (qty=4)', stok: '60', bayar: 'LUNAS', http: '-' },
    steps: [
      {
        from: 'browser', to: 'frontend', kind: 'route',
        label: 'POST /pesanan-dine-in/delete (id = 5)',
        node: 'frontend:PesananDineInController.deletePesananDineIn',
        line: 'pesananDineInProcess.deletePesananDineInById(pesanan.getId());',
        text: 'Kasir mengonfirmasi penghapusan transaksi DI-18122026-1005 (4 porsi Es Teh Manis) lewat modal konfirmasi.',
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
        label: 'UPDATE menu SET stok = 60 + 4 (64)',
        node: 'backend:PesananDineInService.deletePesananDineInById',
        line: 'menu.setStok((menu.getStok() != null ? menu.getStok() : 0) + existing.getJumlah());',
        state: { stok: '64 (+4)' },
        text: 'Sebelum baris transaksi dihapus, service mengambil data existing dan mengembalikan 4 porsi ke stok Es Teh Manis.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'DELETE FROM pesanan_dine_in WHERE id = 5',
        node: 'backend:PesananDineInService.deletePesananDineInById',
        line: 'pesananDineInRepository.deleteById(id);',
        state: { pesanan: 'DELETED', http: '200 OK' },
        text: 'Transaksi dihapus dari database dan respons 200 OK dikirim kembali ke frontend.',
      },
      {
        from: 'frontend', to: 'browser', kind: 'route',
        label: '302 redirect + Toast Sukses',
        node: 'frontend:PesananDineInController.deletePesananDineIn',
        line: 'redirectAttributes.addFlashAttribute("toastType", "success");',
        sees: 'Baris DI-1005 hilang dari tabel, dan stok Es Teh Manis di halaman Menu bertambah +4.',
        text: 'Penghapusan selesai secara atomik di dalam satu transaksi Spring.',
      },
    ],
  },
  {
    id: 'postman-api',
    group: 'master & postman',
    title: 'Uji Langsung REST API via Postman (40 Request)',
    summary: 'Pengujian backend REST API secara langsung tanpa frontend menggunakan warkop.postman_collection.json (sukses 200 & error 400).',
    initialState: { pesanan: 'DI-1001..5', stok: '50', bayar: 'MIXED', http: '-' },
    steps: [
      {
        from: 'postman', to: 'backend', kind: 'http',
        label: 'GET :8090/pesanan-dine-in/getAll',
        node: 'backend:PesananDineInController.getAllPesananDineIn',
        line: 'response.setData(pesananDineInService.getAllPesananDineIn());',
        text: 'Postman memanggil langsung backend REST API untuk membaca semua transaksi Dine-In beserta objek relasi bersarang.',
      },
      {
        from: 'backend', to: 'mysql', kind: 'db',
        label: 'SELECT * FROM pesanan_dine_in JOIN master',
        node: 'backend:PesananDineInService.getAllPesananDineIn',
        line: 'return pesananDineInRepository.findAll();',
        state: { http: '200 OK' },
        text: 'Hibernate mengambil seluruh baris transaksi beserta relasi @ManyToOne Pelanggan, Karyawan, dan Menu.',
      },
      {
        from: 'backend', to: 'postman', kind: 'http',
        label: '200 OK  ApiResponse {status, data: [...]}',
        node: 'backend:ApiResponse',
        line: 'public class ApiResponse',
        sees: 'JSON bersih dengan status.responseCode = 200 dan list data transaksi lengkap.',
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
