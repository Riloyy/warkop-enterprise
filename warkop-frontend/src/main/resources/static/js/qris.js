(function () {
  function tlv(tag, value) {
    const str = String(value);
    const len = String(str.length).padStart(2, '0');
    return tag + len + str;
  }

  // Standard CRC-16/CCITT-FALSE used by EMVCo / QRIS
  function crc16Ccitt(payload) {
    let crc = 0xffff;
    for (let i = 0; i < payload.length; i++) {
      crc ^= payload.charCodeAt(i) << 8;
      for (let j = 0; j < 8; j++) {
        if ((crc & 0x8000) !== 0) {
          crc = ((crc << 1) ^ 0x1021) & 0xffff;
        } else {
          crc = (crc << 1) & 0xffff;
        }
      }
    }
    return crc.toString(16).toUpperCase().padStart(4, '0');
  }

  function buildQrisPayload(orderNumber, amount) {
    const cleanAmount = Math.max(0, Math.round(Number(amount) || 0));
    const merchantAccount = tlv('00', 'ID.CO.WARKOPNUSANTARA.WWW') + tlv('01', '936009140000123456') + tlv('03', 'UMI');
    const additionalData = tlv('01', (orderNumber || 'ORDER').substring(0, 25));

    const body =
      tlv('00', '01') +
      tlv('01', '12') +
      tlv('26', merchantAccount) +
      tlv('52', '5812') +
      tlv('53', '360') +
      (cleanAmount > 0 ? tlv('54', String(cleanAmount)) : '') +
      tlv('58', 'ID') +
      tlv('59', 'WARKOP NUSANTARA') +
      tlv('60', 'JAKARTA') +
      tlv('61', '12260') +
      tlv('62', additionalData) +
      '6304';

    return body + crc16Ccitt(body);
  }

  function renderQrInto(container, payload) {
    if (!container) return;
    container.innerHTML = '';

    if (typeof window.qrcode === 'function') {
      const qr = window.qrcode(0, 'M');
      qr.addData(payload);
      qr.make();
      container.innerHTML = qr.createSvgTag({ cellSize: 5, margin: 2, scalable: true });
      const svg = container.querySelector('svg');
      if (svg) {
        svg.setAttribute('role', 'img');
        svg.setAttribute('aria-label', 'Kode QRIS Pembayaran Warkop Nusantara');
        svg.style.width = '100%';
        svg.style.height = 'auto';
        svg.style.display = 'block';
      }
      return;
    }

    container.innerHTML =
      '<div class="p-3 border rounded text-center small text-muted">Library QR belum termuat. Pastikan koneksi internet aktif.</div>';
  }

  function formatRupiah(amount) {
    return 'Rp ' + Math.round(Number(amount) || 0).toLocaleString('id-ID');
  }

  // Dipakai halaman form pemesanan untuk menampilkan QRIS sebelum pesanan disimpan.
  window.warkopQris = {
    payload: buildQrisPayload,
    render: renderQrInto,
    formatRupiah: formatRupiah
  };

  document.addEventListener('DOMContentLoaded', () => {
    // 1. Render inline QRIS blocks (e.g., on struk/print.html)
    document.querySelectorAll('[data-qris-inline="true"]').forEach((el) => {
      const orderNumber = el.getAttribute('data-order-number') || '';
      const amount = el.getAttribute('data-amount') || '0';
      const payload = buildQrisPayload(orderNumber, amount);
      renderQrInto(el, payload);
    });

    // 2. QRIS Payment Modal handler (tersimpan permanen ke backend via form POST)
    const modalQris = document.getElementById('modalQris');
    if (modalQris) {
      modalQris.addEventListener('show.bs.modal', (event) => {
        const trigger = event.relatedTarget;
        if (!trigger) return;

        const orderId = trigger.getAttribute('data-order-id') || '';
        const orderNumber = trigger.getAttribute('data-order-number') || '-';
        const customerName = trigger.getAttribute('data-customer-name') || '-';
        const menuLabel = trigger.getAttribute('data-menu-label') || '-';
        const amount = trigger.getAttribute('data-amount') || '0';
        const orderType = trigger.getAttribute('data-order-type') || 'Dine-In';
        const printUrl = trigger.getAttribute('data-print-url') || '#';
        const payUrl = trigger.getAttribute('data-pay-url') || '#';
        const redirectUrl = trigger.getAttribute('data-redirect-url') || '';
        const payStatus = (trigger.getAttribute('data-pay-status') || 'BELUM_LUNAS').toUpperCase();

        const qrContainer = modalQris.querySelector('#qrisModalSvg');
        const payload = buildQrisPayload(orderNumber, amount);
        renderQrInto(qrContainer, payload);

        const setText = (sel, val) => {
          const node = modalQris.querySelector(sel);
          if (node) node.textContent = val;
        };

        setText('#qrisOrderNumber', orderNumber);
        setText('#qrisCustomerName', customerName);
        setText('#qrisMenuLabel', menuLabel);
        setText('#qrisOrderType', orderType);
        setText('#qrisAmountDisplay', formatRupiah(amount));

        const printLink = modalQris.querySelector('#qrisPrintBtn');
        if (printLink) {
          printLink.setAttribute('href', printUrl);
        }

        const payForm = modalQris.querySelector('#qrisPayForm');
        const idInput = modalQris.querySelector('#qrisOrderIdInput');
        const redirectInput = modalQris.querySelector('#qrisRedirectInput');
        if (payForm) payForm.setAttribute('action', payUrl);
        if (idInput) idInput.value = orderId;
        if (redirectInput) redirectInput.value = redirectUrl;

        const statusBadge = modalQris.querySelector('#qrisPayStatus');
        const confirmBtn = modalQris.querySelector('#qrisConfirmPaidBtn');
        const isPaid = payStatus === 'LUNAS';
        if (statusBadge) {
          statusBadge.textContent = isPaid ? 'Lunas (Tersimpan)' : 'Menunggu pembayaran';
          statusBadge.className = isPaid ? 'qris-status-pill paid' : 'qris-status-pill waiting';
        }
        if (confirmBtn) {
          confirmBtn.disabled = isPaid;
          confirmBtn.textContent = isPaid ? 'Sudah Lunas' : 'Konfirmasi Lunas';
        }
      });
    }

    // 3. Dedicated receipt print button
    const btnPrint = document.getElementById('btnPrintStruk');
    if (btnPrint) {
      btnPrint.addEventListener('click', () => {
        window.print();
      });
    }
  });
})();
