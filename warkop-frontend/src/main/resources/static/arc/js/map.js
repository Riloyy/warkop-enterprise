import { h, createPane } from './dom.js';

const TIERS = [
  {
    title: '1. VIEW (THYMELEAF + JS)',
    color: 'var(--yellow)',
    items: [
      { name: 'dashboard.html', meta: 'Ringkasan omzet, rincian Member/Non-Member & 6 terbaru', file: 'warkop-frontend/src/main/resources/templates/dashboard.html' },
      { name: 'pelanggan/showAll.html', meta: '2 Tab terpisah: Member vs Non-Member + Jadikan Member', file: 'warkop-frontend/src/main/resources/templates/pelanggan/showAll.html' },
      { name: 'dinein/add.html & showAll.html', meta: 'Multi-menu cart, bayar Tunai/QRIS/Transfer/Bayar Nanti & daftar', file: 'warkop-frontend/src/main/resources/templates/dinein/add.html' },
      { name: 'takeaway/add.html & showAll.html', meta: 'Multi-menu Takeaway, bayar multi-metode & daftar transaksi', file: 'warkop-frontend/src/main/resources/templates/takeaway/add.html' },
      { name: 'pembayaran/showAll.html & detail.html', meta: 'Riwayat pembayaran (PAY-...) + rekap Tunai/QRIS/Transfer', file: 'warkop-frontend/src/main/resources/templates/pembayaran/showAll.html' },
      { name: 'struk/print.html & qris.js', meta: 'Struk 80mm multi-menu, metode bayar, kembalian & QRIS EMVCo', file: 'warkop-frontend/src/main/resources/templates/struk/print.html' },
    ],
  },
  {
    title: '2. FRONTEND :8080 (MVC + RESTTEMPLATE)',
    color: 'var(--blue)',
    items: [
      { name: 'DashboardController', meta: 'GET / -> omzet, hitung Member/Non-Member & 6 terbaru', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/DashboardController.java' },
      { name: 'PelangganController', meta: 'Pisah Tab Member/Non-Member, Tambah Member & Upgrade', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PelangganController.java' },
      { name: 'PesananFormHelper', meta: 'Auto-create pelanggan baru sebagai NON_MEMBER & parse cart', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananFormHelper.java' },
      { name: 'PesananDineInController', meta: 'Header–detail multi-menu, auto LUNAS, /struk & /bayar', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananDineInController.java' },
      { name: 'PembayaranController', meta: 'GET /pembayaran/ -> rekap metode & riwayat bukti bayar', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PembayaranController.java' },
      { name: 'PesananTakeawayController', meta: 'Header–detail multi-menu, auto LUNAS, /struk & /bayar', file: 'warkop-frontend/src/main/java/com/warkop/frontend/controller/PesananTakeawayController.java' },
    ],
  },
  {
    title: '3. BACKEND :8090 (REST API + SERVICE)',
    color: 'var(--green)',
    items: [
      { name: 'PelangganService', meta: 'Validasi MEMBER vs NON_MEMBER + proteksi hapus FK (400)', file: 'src/main/java/com/warkop/service/PelangganService.java' },
      { name: 'Menu / Karyawan Service', meta: 'Validasi master + proteksi hapus FK (400)', file: 'src/main/java/com/warkop/service/MenuService.java' },
      { name: 'PesananDineInService', meta: 'Multi-menu details, stok per item, DI-..., LUNAS, ID DESC', file: 'src/main/java/com/warkop/service/PesananDineInService.java' },
      { name: 'PesananTakeawayService', meta: 'Multi-menu details, stok per item, TA-..., LUNAS, ID DESC', file: 'src/main/java/com/warkop/service/PesananTakeawayService.java' },
      { name: 'PembayaranService', meta: 'Catat otomatis PAY-... + waktu_bayar saat pesanan Lunas', file: 'src/main/java/com/warkop/service/PembayaranService.java' },
      { name: 'GlobalExceptionHandler', meta: 'Respon Status JSON konsisten (200 / 400)', file: 'src/main/java/com/warkop/exception/GlobalExceptionHandler.java' },
    ],
  },
  {
    title: '4. MYSQL db_warkop (8 TABEL)',
    color: 'var(--sage)',
    items: [
      { name: 'menu & karyawan (Master)', meta: 'menu (harga, stok) & karyawan (jabatan, gaji)', file: 'src/main/java/com/warkop/entity/Menu.java' },
      { name: 'pelanggan (Master)', meta: 'id, nama, no_hp, alamat, tanggal_daftar, tipe_pelanggan', file: 'src/main/java/com/warkop/entity/Pelanggan.java' },
      { name: 'pesanan_dine_in + detail', meta: 'Header DI-... + @OneToMany pesanan_dine_in_detail', file: 'src/main/java/com/warkop/entity/PesananDineIn.java' },
      { name: 'pesanan_takeaway + detail', meta: 'Header TA-... + @OneToMany pesanan_takeaway_detail', file: 'src/main/java/com/warkop/entity/PesananTakeaway.java' },
      { name: 'pembayaran (Riwayat Bayar)', meta: 'PAY-..., metode, total, uang_bayar, kembalian, waktu_bayar', file: 'src/main/java/com/warkop/entity/Pembayaran.java' },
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
      h('div', { class: 'map-sub' }, '3 Data Master (Menu, Pelanggan Member/Non-Member, Karyawan) + 2 Transaksi Multi-Menu (Header–Detail) + MySQL db_warkop'),
      h('div', { class: 'map-tiers' },
        ...TIERS.map((tier) =>
          h('div', { class: 'map-tier' },
            h('div', { class: 'map-tier-head', style: `color:${tier.color}` }, tier.title),
            ...tier.items.map((it) =>
              h('a', { class: 'map-card', href: `#/code/${encodeURIComponent(it.file)}/1` },
                h('div', { class: 'mc-name' }, it.name),
                h('div', { class: 'mc-meta' }, it.meta)))))))
  );

  app.setStatus({ mode: 'map', b: 'warkop-enterprise', c: '4 layer · 30 endpoint · 8 tabel MySQL', y: 'MAP' });
  return {};
}
