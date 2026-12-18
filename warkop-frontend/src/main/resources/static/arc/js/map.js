import { h, createPane } from './dom.js';

const TIERS = [
  {
    title: '1. VIEW (THYMELEAF + JS)',
    color: 'var(--yellow)',
    items: [
      { name: 'dashboard.html', meta: 'Ringkasan omzet & 5 modul', file: 'warkop-frontend/src/main/resources/templates/dashboard.html' },
      { name: 'dinein/add.html & showAll.html', meta: 'Form datalist + tabel Dine-In + modal hapus', file: 'warkop-frontend/src/main/resources/templates/dinein/add.html' },
      { name: 'takeaway/add.html & showAll.html', meta: 'Form datalist + tabel Takeaway', file: 'warkop-frontend/src/main/resources/templates/takeaway/add.html' },
      { name: 'struk/print.html & qris.js', meta: 'Struk termal 80mm + QRIS EMVCo CRC-16', file: 'warkop-frontend/src/main/resources/templates/struk/print.html' },
      { name: 'fragments/layout.html', meta: 'Navbar, Toast, Modal QRIS (POST /bayar)', file: 'warkop-frontend/src/main/resources/templates/fragments/layout.html' },
    ],
  },
  {
    title: '2. FRONTEND :8080 (MVC + RESTTEMPLATE)',
    color: 'var(--blue)',
    items: [
      { name: 'DashboardController', meta: 'GET / -> agregasi omzet Dine-In & Takeaway', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/DashboardController.java' },
      { name: 'Menu / Pelanggan / Karyawan Controller', meta: 'CRUD 3 Data Master + Toast', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/MenuController.java' },
      { name: 'PesananDineInController', meta: 'CRUD + /struk + POST /bayar', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananDineInController.java' },
      { name: 'PesananTakeawayController', meta: 'CRUD + /struk + POST /bayar', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananTakeawayController.java' },
      { name: 'BaseProcess + 5 Process', meta: 'RestTemplate GET/POST/PUT/DELETE', file: 'warkop-frontend/src/main/java/com/warkop/frontend/process/PesananDineInProcess.java' },
    ],
  },
  {
    title: '3. BACKEND :8090 (REST API + SERVICE)',
    color: 'var(--green)',
    items: [
      { name: 'Menu / Pelanggan / Karyawan Service', meta: 'Validasi master + proteksi hapus FK (400)', file: 'src/main/java/com/warkop/service/MenuService.java' },
      { name: 'PesananDineInService', meta: '3 FK, potong/restore stok, DI-..., LUNAS', file: 'src/main/java/com/warkop/service/PesananDineInService.java' },
      { name: 'PesananTakeawayService', meta: '3 FK, potong/restore stok, TA-..., LUNAS', file: 'src/main/java/com/warkop/service/PesananTakeawayService.java' },
      { name: 'PesananDineInController', meta: '@RestController 6 endpoint termasuk /bayar/{id}', file: 'src/main/java/com/warkop/controller/PesananDineInController.java' },
      { name: 'GlobalExceptionHandler', meta: 'Respon Status JSON konsisten', file: 'src/main/java/com/warkop/exception/GlobalExceptionHandler.java' },
    ],
  },
  {
    title: '4. MYSQL db_warkop (5 TABEL)',
    color: 'var(--sage)',
    items: [
      { name: 'menu (Master 1)', meta: 'id, nama, kategori, harga, stok', file: 'src/main/java/com/warkop/entity/Menu.java' },
      { name: 'pelanggan (Master 2)', meta: 'id, nama, no_hp, alamat, tanggal_daftar', file: 'src/main/java/com/warkop/entity/Pelanggan.java' },
      { name: 'karyawan (Master 3)', meta: 'id, nama, jabatan, no_hp, gaji', file: 'src/main/java/com/warkop/entity/Karyawan.java' },
      { name: 'pesanan_dine_in (Transaksi 1)', meta: '3 @ManyToOne + nomor_meja + status_pembayaran', file: 'src/main/java/com/warkop/entity/PesananDineIn.java' },
      { name: 'pesanan_takeaway (Transaksi 2)', meta: '3 @ManyToOne + metode_ambil + status_pembayaran', file: 'src/main/java/com/warkop/entity/PesananTakeaway.java' },
    ],
  },
];

export function mountMap(app, container) {
  const mapPane = createPane('architecture map');
  container.style.gridTemplateColumns = '1fr';
  container.replaceChildren(h('div', { class: 'col' }, mapPane.root));
  mapPane.setExtra('klik kartu mana saja untuk membuka kode sumber aslinya di 4:code');

  mapPane.body.replaceChildren(
    h('div', { class: 'map-wrap' },
      h('div', { class: 'map-title' }, 'Peta Arsitektur Full-Stack — Warkop Nusantara (PG191)'),
      h('div', { class: 'map-sub' }, '3 Data Master (Menu, Pelanggan, Karyawan) + 2 Data Transaksi (Pesanan Dine-In & Takeaway) + MySQL db_warkop'),
      h('div', { class: 'map-tiers' },
        ...TIERS.map((tier) =>
          h('div', { class: 'map-tier' },
            h('div', { class: 'map-tier-head', style: `color:${tier.color}` }, tier.title),
            ...tier.items.map((it) =>
              h('a', { class: 'map-card', href: `#/code/${encodeURIComponent(it.file)}/1` },
                h('div', { class: 'mc-name' }, it.name),
                h('div', { class: 'mc-meta' }, it.meta)))))))
  );

  app.setStatus({ mode: 'map', b: 'warkop-enterprise', c: '4 layer · 27 endpoint · 5 tabel MySQL', y: 'MAP' });
  return {};
}
