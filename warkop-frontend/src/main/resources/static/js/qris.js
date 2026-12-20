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

  function formatDigits(digits) {
    if (!digits) return '';
    return String(digits).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  }

  function parseDigits(val) {
    const clean = String(val || '').replace(/[^\d]/g, '').replace(/^0+(?=\d)/, '');
    return clean ? Number(clean) : 0;
  }

  function methodLabel(code) {
    const upper = String(code || 'QRIS').toUpperCase();
    if (upper === 'TUNAI') return 'Tunai';
    if (upper === 'TRANSFER') return 'Transfer Bank';
    return 'QRIS';
  }

  // Dipakai halaman form pemesanan untuk menampilkan QRIS & utilitas format rupiah.
  window.warkopQris = {
    payload: buildQrisPayload,
    render: renderQrInto,
    formatRupiah: formatRupiah,
    formatDigits: formatDigits,
    parseDigits: parseDigits
  };

  document.addEventListener('DOMContentLoaded', () => {
    // 1. Render inline QRIS blocks (e.g., on struk/print.html)
    document.querySelectorAll('[data-qris-inline="true"]').forEach((el) => {
      const orderNumber = el.getAttribute('data-order-number') || '';
      const amount = el.getAttribute('data-amount') || '0';
      const payload = buildQrisPayload(orderNumber, amount);
      renderQrInto(el, payload);
    });

    // 1b. Copy rekening helper buttons
    document.addEventListener('click', (event) => {
      const btn = event.target.closest('[data-copy-text]');
      if (!btn) return;
      const text = btn.getAttribute('data-copy-text') || '';
      if (!text) return;
      const orig = btn.textContent;
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(() => {
          btn.textContent = 'Tersalin!';
          setTimeout(() => { btn.textContent = orig; }, 1400);
        }).catch(() => {});
      }
    });

    // 2. Existing-Order Multi-Method Payment Modal handler (#modalQris)
    const modalQris = document.getElementById('modalQris');
    if (modalQris) {
      let currentAmount = 0;
      let currentMethod = 'TUNAI';
      let isCurrentlyPaid = false;

      const methodInput = modalQris.querySelector('#qrisMethodInput');
      const cashHidden = modalQris.querySelector('#qrisCashAmountInput');
      const cashInput = modalQris.querySelector('#existingCashInput');
      const changeBox = modalQris.querySelector('#existingChangeBox');
      const changeLabel = modalQris.querySelector('#existingChangeLabel');
      const changeValue = modalQris.querySelector('#existingChangeValue');
      const confirmBtn = modalQris.querySelector('#qrisConfirmPaidBtn');
      const selectorWrap = modalQris.querySelector('#modalPaySelector');
      const paidSummary = modalQris.querySelector('#modalPaidSummary');
      const paidMethodLabel = modalQris.querySelector('#modalPaidMethodLabel');
      const paidCashRows = modalQris.querySelector('#modalPaidCashRows');
      const paidAmountVal = modalQris.querySelector('#modalPaidAmountVal');
      const paidChangeVal = modalQris.querySelector('#modalPaidChangeVal');

      const panelTunai = modalQris.querySelector('#existingPanelTunai');
      const panelQris = modalQris.querySelector('#existingPanelQris');
      const panelTransfer = modalQris.querySelector('#existingPanelTransfer');

      const syncExistingCash = () => {
        if (isCurrentlyPaid) return;
        const cash = parseDigits(cashInput?.value || '');
        if (cashInput) {
          cashInput.value = cash > 0 ? formatDigits(String(cash)) : '';
        }
        if (cashHidden) {
          cashHidden.value = currentMethod === 'TUNAI' && cash > 0 ? String(cash) : '';
        }
        if (currentMethod !== 'TUNAI') {
          if (confirmBtn) confirmBtn.disabled = false;
          return;
        }
        const diff = cash - currentAmount;
        if (cash < currentAmount) {
          if (changeBox) changeBox.classList.add('insufficient');
          if (changeLabel) changeLabel.textContent = 'Uang kurang';
          if (changeValue) changeValue.textContent = formatRupiah(Math.abs(diff));
          if (confirmBtn) confirmBtn.disabled = true;
        } else {
          if (changeBox) changeBox.classList.remove('insufficient');
          if (changeLabel) changeLabel.textContent = 'Kembalian';
          if (changeValue) changeValue.textContent = formatRupiah(diff);
          if (confirmBtn) confirmBtn.disabled = false;
        }
      };

      const selectExistingMethod = (method) => {
        currentMethod = method;
        if (methodInput) methodInput.value = method;
        modalQris.querySelectorAll('[data-existing-method]').forEach((b) => {
          b.classList.toggle('active', b.getAttribute('data-existing-method') === method);
        });
        if (panelTunai) panelTunai.hidden = method !== 'TUNAI';
        if (panelQris) panelQris.hidden = method !== 'QRIS';
        if (panelTransfer) panelTransfer.hidden = method !== 'TRANSFER';
        if (confirmBtn && !isCurrentlyPaid) {
          confirmBtn.textContent = 'Konfirmasi Lunas (' + methodLabel(method) + ')';
        }
        syncExistingCash();
      };

      modalQris.querySelectorAll('[data-existing-method]').forEach((btn) => {
        btn.addEventListener('click', () => selectExistingMethod(btn.getAttribute('data-existing-method') || 'TUNAI'));
      });

      if (cashInput) {
        cashInput.addEventListener('input', syncExistingCash);
      }

      modalQris.querySelectorAll('[data-existing-cash]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const val = btn.getAttribute('data-existing-cash');
          const num = val === 'exact' ? Math.round(currentAmount) : Number(val || 0);
          if (cashInput) cashInput.value = formatDigits(String(num));
          syncExistingCash();
        });
      });

      modalQris.addEventListener('show.bs.modal', (event) => {
        const trigger = event.relatedTarget;
        if (!trigger) return;

        const orderId = trigger.getAttribute('data-order-id') || '';
        const orderNumber = trigger.getAttribute('data-order-number') || '-';
        const customerName = trigger.getAttribute('data-customer-name') || '-';
        const menuLabel = trigger.getAttribute('data-menu-label') || '-';
        const amount = Number(trigger.getAttribute('data-amount') || '0');
        const orderType = trigger.getAttribute('data-order-type') || 'Dine-In';
        const printUrl = trigger.getAttribute('data-print-url') || '#';
        const payUrl = trigger.getAttribute('data-pay-url') || '#';
        const redirectUrl = trigger.getAttribute('data-redirect-url') || '';
        const payStatus = (trigger.getAttribute('data-pay-status') || 'BELUM_LUNAS').toUpperCase();
        const payMethod = (trigger.getAttribute('data-pay-method') || 'QRIS').toUpperCase();
        const paidAmount = Number(trigger.getAttribute('data-paid-amount') || '0');
        const changeAmount = Number(trigger.getAttribute('data-change-amount') || '0');

        currentAmount = Math.round(amount || 0);
        isCurrentlyPaid = payStatus === 'LUNAS';

        const qrContainer = modalQris.querySelector('#qrisModalSvg');
        renderQrInto(qrContainer, buildQrisPayload(orderNumber, currentAmount));

        const setText = (sel, val) => {
          const node = modalQris.querySelector(sel);
          if (node) node.textContent = val;
        };

        setText('#qrisOrderNumber', orderNumber);
        setText('#qrisCustomerName', customerName);
        setText('#qrisMenuLabel', menuLabel);
        setText('#qrisOrderType', orderType);
        setText('#qrisAmountDisplay', formatRupiah(currentAmount));

        const printLink = modalQris.querySelector('#qrisPrintBtn');
        if (printLink) printLink.setAttribute('href', printUrl);

        const payForm = modalQris.querySelector('#qrisPayForm');
        const idInput = modalQris.querySelector('#qrisOrderIdInput');
        const redirectInput = modalQris.querySelector('#qrisRedirectInput');
        if (payForm) payForm.setAttribute('action', payUrl);
        if (idInput) idInput.value = orderId;
        if (redirectInput) redirectInput.value = redirectUrl;

        const statusBadge = modalQris.querySelector('#qrisPayStatus');
        if (statusBadge) {
          statusBadge.textContent = isCurrentlyPaid
            ? 'Lunas (' + methodLabel(payMethod) + ')'
            : 'Menunggu pembayaran';
          statusBadge.className = isCurrentlyPaid ? 'qris-status-pill paid' : 'qris-status-pill waiting';
        }

        if (isCurrentlyPaid) {
          if (selectorWrap) selectorWrap.hidden = true;
          if (paidSummary) paidSummary.hidden = false;
          if (paidMethodLabel) paidMethodLabel.textContent = methodLabel(payMethod);
          if (paidCashRows) paidCashRows.hidden = !(payMethod === 'TUNAI' && paidAmount > 0);
          if (paidAmountVal) paidAmountVal.textContent = formatRupiah(paidAmount);
          if (paidChangeVal) paidChangeVal.textContent = formatRupiah(changeAmount);
          if (confirmBtn) {
            confirmBtn.disabled = true;
            confirmBtn.textContent = 'Sudah Lunas';
          }
        } else {
          if (selectorWrap) selectorWrap.hidden = false;
          if (paidSummary) paidSummary.hidden = true;
          if (cashInput) cashInput.value = formatDigits(String(currentAmount));
          selectExistingMethod('TUNAI');
        }
      });
    }

    // 3. Receipt page payment method selector (struk/print.html)
    const receiptMethodSelect = document.getElementById('receiptMetodePembayaran');
    const receiptCashWrap = document.getElementById('receiptCashWrap');
    const receiptCashDisplay = document.getElementById('receiptCashDisplay');
    const receiptCashHidden = document.getElementById('receiptCashHidden');
    const receiptChangeText = document.getElementById('receiptChangeText');
    const receiptPayBtn = document.getElementById('btnMarkPaidReceipt');
    if (receiptMethodSelect && receiptPayBtn) {
      const receiptTotal = Math.round(Number(receiptMethodSelect.getAttribute('data-total') || '0'));
      const syncReceiptPay = () => {
        const m = receiptMethodSelect.value;
        const isTunai = m === 'TUNAI';
        if (receiptCashWrap) receiptCashWrap.hidden = !isTunai;
        if (!isTunai) {
          if (receiptCashHidden) receiptCashHidden.value = '';
          receiptPayBtn.disabled = false;
          receiptPayBtn.textContent = 'Konfirmasi Lunas (' + methodLabel(m) + ')';
          return;
        }
        const cash = parseDigits(receiptCashDisplay?.value || '');
        if (receiptCashDisplay) receiptCashDisplay.value = cash > 0 ? formatDigits(String(cash)) : '';
        if (receiptCashHidden) receiptCashHidden.value = cash > 0 ? String(cash) : '';
        const diff = cash - receiptTotal;
        if (cash < receiptTotal) {
          if (receiptChangeText) {
            receiptChangeText.textContent = 'Uang kurang ' + formatRupiah(Math.abs(diff));
            receiptChangeText.className = 'small fw-semibold text-danger mt-1';
          }
          receiptPayBtn.disabled = true;
        } else {
          if (receiptChangeText) {
            receiptChangeText.textContent = 'Kembalian: ' + formatRupiah(diff);
            receiptChangeText.className = 'small fw-semibold mt-1';
            receiptChangeText.style.color = 'var(--kopi-susu)';
          }
          receiptPayBtn.disabled = false;
        }
        receiptPayBtn.textContent = 'Konfirmasi Lunas (Tunai)';
      };
      receiptMethodSelect.addEventListener('change', syncReceiptPay);
      receiptCashDisplay?.addEventListener('input', syncReceiptPay);
      if (receiptCashDisplay && !receiptCashDisplay.value) {
        receiptCashDisplay.value = formatDigits(String(receiptTotal));
      }
      syncReceiptPay();
    }

    // 4. Dedicated receipt print buttons (tanpa inline onclick agar sesuai strict CSP)
    const btnPrint = document.getElementById('btnPrintStruk');
    if (btnPrint) {
      btnPrint.addEventListener('click', () => {
        window.print();
      });
    }
    document.querySelectorAll('[data-print-trigger="true"]').forEach((btn) => {
      btn.addEventListener('click', () => {
        window.print();
      });
    });

    // 5. Auto-open QRIS modal bila query openQrisId diset (tanpa inline <script>)
    const autoTrigger = document.getElementById('qrisOpenTrigger');
    if (autoTrigger) {
      autoTrigger.click();
    }
  });
})();
